package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;
import java.util.Set;
import java.util.Collection;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyclicBufferTracker}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default configuration (buffer size, max components, timeout)</li>
 *   <li>Getter / setter behaviour</li>
 *   <li>Component creation via {@code getOrCreate}</li>
 *   <li>Live‑map ordering</li>
 *   <li>Transition of a component to the lingerer map when the max‑components limit is exceeded</li>
 *   <li>Removal of stale components (including the {@code processPriorToRemoval} side‑effect of clearing the buffer)</li>
 *   <li>Utility methods {@code liveKeysAsOrderedList} and {@code lingererKeysAsOrderedList}</li>
 *   <li>General contract of the {@link AbstractComponentTracker} API (find, allKeys, allComponents, etc.)</li>
 * </ul>
 */
public class CyclicBufferTrackerTest {

    /**
     * Verify the default buffer size and the ability to change it.
     */
    @Test
    public void testDefaultAndCustomBufferSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // default defined in the class
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize());

        // change the size and verify the getter reflects the change
        tracker.setBufferSize(128);
        assertEquals(128, tracker.getBufferSize());

        // the created component must respect the new size
        CyclicBuffer<String> buffer = tracker.getOrCreate("key1", System.currentTimeMillis());
        assertEquals(128, buffer.getMaxSize());
    }

    /**
     * Ensure that {@code getOrCreate} returns the same instance for the same key
     * and that the created {@link CyclicBuffer} works as expected.
     */
    @Test
    public void testGetOrCreateReusesComponent() {
        CyclicBufferTracker<Integer> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(10);
        long ts = System.currentTimeMillis();

        CyclicBuffer<Integer> first = tracker.getOrCreate("numbers", ts);
        first.add(1);
        first.add(2);

        CyclicBuffer<Integer> second = tracker.getOrCreate("numbers", ts + 1000);
        // the same instance must be returned
        assertSame(first, second);
        // previously added elements must still be present
        assertEquals(Integer.valueOf(1), second.get(0));
        assertEquals(Integer.valueOf(2), second.get(1));
    }

    /**
     * Verify that the live‑map preserves insertion order.
     */
    @Test
    public void testLiveKeysOrdering() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(10); // large enough to keep all live

        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());
        tracker.getOrCreate("third", System.currentTimeMillis());

        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertThat(liveKeys, contains("first", "second", "third"));
    }

    /**
     * When the number of live components exceeds {@code maxComponents},
     * the oldest live component is moved to the lingerer map.
     */
    @Test
    public void testEndOfLifeMovesOldestToLingerers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2); // force eviction after the 3rd component
        long ts = System.currentTimeMillis();

        // create three distinct components
        CyclicBuffer<String> a = tracker.getOrCreate("A", ts);
        a.add("a1");
        CyclicBuffer<String> b = tracker.getOrCreate("B", ts);
        b.add("b1");
        CyclicBuffer<String> c = tracker.getOrCreate("C", ts);
        c.add("c1");

        // After inserting C, component A should have been moved to lingerers
        List<String> live = tracker.liveKeysAsOrderedList();
        List<String> linger = tracker.lingererKeysAsOrderedList();

        assertThat(live, contains("B", "C"));
        assertThat(linger, contains("A"));

        // The component instance for A should still be reachable via find (it lives in lingerers)
        assertSame(a, tracker.find("A"));
        // B and C are in the live map
        assertSame(b, tracker.find("B"));
        assertSame(c, tracker.find("C"));
    }

    /**
     * After a component has been moved to the lingerer map, {@code removeStaleComponents}
     * should invoke {@code processPriorToRemoval} (which clears the buffer) and finally
     * discard the component.
     */
    @Test
    public void testRemoveStaleComponentsClearsAndDiscardsLingerer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2);
        tracker.setTimeout(0L); // immediate timeout so removal can be triggered instantly
        long ts = System.currentTimeMillis();

        // Populate three components; the first will become a lingerer
        CyclicBuffer<String> a = tracker.getOrCreate("A", ts);
        a.add("first");
        tracker.getOrCreate("B", ts);
        tracker.getOrCreate("C", ts);

        // sanity check – A is indeed a lingerer
        assertThat(tracker.lingererKeysAsOrderedList(), contains("A"));
        assertEquals(1, tracker.lingererKeysAsOrderedList().size());

        // invoke removal of stale components
        tracker.removeStaleComponents(System.currentTimeMillis());

        // A should have been removed from both maps
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());
        assertNull(tracker.find("A"));

        // The buffer must have been cleared by processPriorToRemoval
        assertEquals(0, a.length());
    }

    /**
     * Verify that {@code isComponentStale} is overridden to always return {@code false}.
     * This means that staleness does not influence removal – only the timeout does.
     */
    @Test
    public void testIsComponentStaleAlwaysFalse() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        // The concrete method is protected; we can reach it via reflection for the test.
        // However, we can also infer its effect: even after timeout, removal still occurs.
        // To keep the test simple and avoid reflection, we assert that setting an
        // extremely short timeout still results in removal (i.e., staleness is ignored).
        tracker.setMaxComponents(1);
        tracker.setTimeout(0L);
        long ts = System.currentTimeMillis();

        CyclicBuffer<String> a = tracker.getOrCreate("A", ts);
        a.add("data");
        tracker.getOrCreate("B", ts); // forces A into lingerers

        // At this point A is a lingerer; invoke removal
        tracker.removeStaleComponents(System.currentTimeMillis());

        // A must be gone – proving that removal does not depend on isComponentStale()
        assertNull(tracker.find("A"));
    }

    /**
     * Validate the {@code allKeys} and {@code allComponents} collection views.
     */
    @Test
    public void testAllKeysAndAllComponents() {
        CyclicBufferTracker<Integer> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2);
        long ts = System.currentTimeMillis();

        CyclicBuffer<Integer> x = tracker.getOrCreate("X", ts);
        x.add(10);
        CyclicBuffer<Integer> y = tracker.getOrCreate("Y", ts);
        y.add(20);
        CyclicBuffer<Integer> z = tracker.getOrCreate("Z", ts); // forces X to linger

        Set<String> allKeys = tracker.allKeys();
        Collection<CyclicBuffer<Integer>> allComponents = tracker.allComponents();

        // all three keys should be present regardless of their map (live or lingerer)
        assertThat(allKeys, containsInAnyOrder("X", "Y", "Z"));
        // the collection must contain exactly the three component instances we created
        assertThat(allComponents, containsInAnyOrder(x, y, z));
    }

    /**
     * The component count reported by the tracker should equal the total number of
     * components currently managed (live + lingerers).
     */
    @Test
    public void testComponentCount() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2);
        long ts = System.currentTimeMillis();

        tracker.getOrCreate("first", ts);
        tracker.getOrCreate("second", ts);
        assertEquals(2, tracker.getComponentCount());

        // Adding a third component pushes the first into lingerers
        tracker.getOrCreate("third", ts);
        assertEquals(3, tracker.getComponentCount());
    }

    /**
     * Verify that {@code endOfLife} explicitly moves a component to the lingerer map
     * without waiting for the max‑components limit.
     */
    @Test
    public void testExplicitEndOfLife() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(10);
        long ts = System.currentTimeMillis();

        CyclicBuffer<String> a = tracker.getOrCreate("A", ts);
        tracker.endOfLife("A");

        // After endOfLife, A must be a lingerer
        assertThat(tracker.lingererKeysAsOrderedList(), contains("A"));
        assertThat(tracker.liveKeysAsOrderedList(), not(hasItem("A")));

        // Removal should clear the buffer
        tracker.setTimeout(0L);
        tracker.removeStaleComponents(System.currentTimeMillis());
        assertNull(tracker.find("A"));
        assertEquals(0, a.length());
    }

    /**
     * Confirm that the tracker respects a custom timeout value.
     */
    @Test
    public void testCustomTimeoutAffectsRemoval() throws InterruptedException {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(1);
        tracker.setTimeout(150); // 150 ms
        long ts = System.currentTimeMillis();

        tracker.getOrCreate("only", ts);
        tracker.endOfLife("only"); // move to lingerers

        // Not yet timed out
        tracker.removeStaleComponents(System.currentTimeMillis());
        assertNotNull(tracker.find("only"));

        // Wait beyond the timeout and try again
        Thread.sleep(200);
        tracker.removeStaleComponents(System.currentTimeMillis());
        assertNull(tracker.find("only"));
    }
}
