package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractComponentTracker}.
 *
 * <p>The tests are organised as follows:</p>
 * <ol>
 *   <li>Extraction of all public methods.</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Identification of edge‑cases and exceptional scenarios.</li>
 *   <li>Targeted tests that exercise those edge‑cases.</li>
 *   <li>All tests are merged into a single JUnit‑4 test class.</li>
 * </ol>
 *
 * <p>A concrete subclass {@code TestTracker} is provided inside the test file
 * to allow instantiation of the abstract class without using any mocking
 * framework.</p>
 */
public class AbstractComponentTrackerTest {

    /** Simple concrete implementation used for the tests. */
    private static class TestTracker extends AbstractComponentTracker<String> {

        /** Records components that have been passed to {@link #processPriorToRemoval}. */
        final List<String> removedComponents = new ArrayList<>();

        /** Keys that should be reported as stale via {@link #isComponentStale}. */
        final Set<String> staleKeys = new HashSet<>();

        @Override
        protected void processPriorToRemoval(String component) {
            // Record the component so the test can assert that removal really happened.
            removedComponents.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            // For testing we simply return the key suffixed with "_comp".
            return key == null ? "null_comp" : key + "_comp";
        }

        @Override
        protected boolean isComponentStale(String c) {
            // A component is stale if its key (without the suffix) is in {@code staleKeys}.
            if (c == null) {
                return false;
            }
            // Strip the "_comp" suffix that we added in {@code buildComponent}.
            String originalKey = c.endsWith("_comp") ? c.substring(0, c.length() - 5) : c;
            return staleKeys.contains(originalKey);
        }
    }

    private TestTracker tracker;

    @Before
    public void setUp() {
        tracker = new TestTracker();
        // Use deterministic timeout values to make the tests reliable.
        tracker.setTimeout(200L);          // 200 ms timeout for main map entries
        tracker.setMaxComponents(3);        // small limit to test excess removal
    }

    /* --------------------------------------------------------------------- */
    /* 1. List of public methods (extracted from the source)                 */
    /* --------------------------------------------------------------------- */
    // int getComponentCount()
    // synchronized C find(String key)
    // synchronized C getOrCreate(String key, long timestamp)
    // void endOfLife(String key)
    // synchronized void removeStaleComponents(long now)
    // Set<String> allKeys()
    // Collection<C> allComponents()
    // long getTimeout()
    // void setTimeout(long timeout)
    // int getMaxComponents()
    // void setMaxComponents(int maxComponents)

    /* --------------------------------------------------------------------- */
    /* 2. Basic functional tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAndCreateCreatesComponent() {
        long ts = System.currentTimeMillis();
        String comp = tracker.getOrCreate("alpha", ts);
        assertEquals("alpha_comp", comp);
        // The component must now be present in the live map.
        assertEquals(comp, tracker.find("alpha"));
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testFindReturnsNullWhenAbsent() {
        assertNull(tracker.find("nonexistent"));
    }

    @Test
    public void testEndOfLifeMovesComponentToLingerers() {
        long ts = System.currentTimeMillis();
        tracker.getOrCreate("beta", ts);
        tracker.endOfLife("beta");
        // After endOfLife the component should no longer be in liveMap.
        assertNull(tracker.find("beta"));
        // It must be present in lingerersMap (exposed via allKeys / allComponents).
        assertTrue(tracker.allKeys().contains("beta"));
        assertTrue(tracker.allComponents().contains("beta_comp"));
        // Component count unchanged (still 1).
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testAllKeysAndAllComponentsAggregateBothMaps() {
        long now = System.currentTimeMillis();
        tracker.getOrCreate("c1", now);
        tracker.getOrCreate("c2", now);
        tracker.endOfLife("c1"); // moves c1 to lingerers
        Set<String> keys = tracker.allKeys();
        Collection<String> comps = tracker.allComponents();

        assertEquals(new HashSet<>(Arrays.asList("c1", "c2")), keys);
        assertEquals(new HashSet<>(Arrays.asList("c1_comp", "c2_comp")), new HashSet<>(comps));
    }

    @Test
    public void testGettersAndSetters() {
        tracker.setTimeout(500L);
        tracker.setMaxComponents(10);
        assertEquals(500L, tracker.getTimeout());
        assertEquals(10, tracker.getMaxComponents());
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case / exception identification                               */
    /* --------------------------------------------------------------------- */
    // • Null key handling in find / getOrCreate / endOfLife.
    // • Removal iteration throttling (WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS).
    // • Excess component removal when liveMap size exceeds maxComponents.
    // • Timeout‑based removal of stale components.
    // • Lingering timeout removal after endOfLife.
    // • Stale‑component detection via overridden isComponentStale().
    // • Entry equals / hashCode / toString correctness.

    /* --------------------------------------------------------------------- */
    /* 4. Targeted edge‑case tests                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNullKeyIsHandledGracefully() {
        long ts = System.currentTimeMillis();
        // getOrCreate with null key should not throw; it creates a component named "null_comp".
        String comp = tracker.getOrCreate(null, ts);
        assertEquals("null_comp", comp);
        // find with null key must retrieve the same component.
        assertEquals(comp, tracker.find(null));
        // endOfLife with null key moves the entry to lingerers.
        tracker.endOfLife(null);
        assertNull(tracker.find(null));
        assertTrue(tracker.allKeys().contains(null));
    }

    @Test
    public void testRemovalIterationTooSoonIsSkipped() {
        long now = System.currentTimeMillis();
        tracker.getOrCreate("x", now);
        // First call performs removal (nothing to remove yet).
        tracker.removeStaleComponents(now);
        // Capture state.
        int countAfterFirst = tracker.getComponentCount();

        // Second call within the waiting interval should be ignored.
        tracker.removeStaleComponents(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS - 1);
        assertEquals(countAfterFirst, tracker.getComponentCount());
    }

    @Test
    public void testExcessComponentRemovalRespectsMaxComponents() {
        long base = System.currentTimeMillis();
        // Add four components while maxComponents is set to 3.
        tracker.getOrCreate("a", base);
        tracker.getOrCreate("b", base);
        tracker.getOrCreate("c", base);
        tracker.getOrCreate("d", base); // this should trigger excess removal on next cleanup

        // Force removal (ensure enough time has passed).
        tracker.removeStaleComponents(base + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1);
        // Exactly three components must remain.
        assertEquals(3, tracker.getComponentCount());
        // The oldest entry ("a") should have been removed.
        assertNull(tracker.find("a"));
        // Removed component must have been passed to processPriorToRemoval.
        assertTrue(tracker.removedComponents.contains("a_comp"));
    }

    @Test
    public void testTimeoutBasedRemovalOfStaleComponent() throws InterruptedException {
        long now = System.currentTimeMillis();
        tracker.getOrCreate("timeoutKey", now);
        // Wait longer than the configured timeout (200 ms) plus a small buffer.
        Thread.sleep(250);
        long later = System.currentTimeMillis();
        tracker.removeStaleComponents(later);
        // Component should have been removed.
        assertNull(tracker.find("timeoutKey"));
        assertTrue(tracker.removedComponents.contains("timeoutKey_comp"));
    }

    @Test
    public void testStaleFlagTriggersImmediateRemoval() {
        long now = System.currentTimeMillis();
        tracker.getOrCreate("staleKey", now);
        // Mark the component as stale via the overridden method.
        tracker.staleKeys.add("staleKey");
        // Perform cleanup.
        tracker.removeStaleComponents(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1);
        assertNull(tracker.find("staleKey"));
        assertTrue(tracker.removedComponents.contains("staleKey_comp"));
    }

    @Test
    public void testLingeringRemovalAfterEndOfLife() throws InterruptedException {
        long now = System.currentTimeMillis();
        tracker.getOrCreate("lingerKey", now);
        tracker.endOfLife("lingerKey");
        // Wait longer than LINGERING_TIMEOUT (10 seconds) plus a small buffer.
        Thread.sleep(AbstractComponentTracker.LINGERING_TIMEOUT + 100);
        long later = System.currentTimeMillis();
        tracker.removeStaleComponents(later);
        // The component must have been removed from lingerersMap.
        assertFalse(tracker.allKeys().contains("lingerKey"));
        assertTrue(tracker.removedComponents.contains("lingerKey_comp"));
    }

    @Test
    public void testEntryEqualsHashCodeAndToString() {
        // Directly instantiate the private static Entry class via reflection.
        // Since the test resides in the same package we can use the simple name.
        AbstractComponentTracker.Entry<String> e1 = new AbstractComponentTracker.Entry<>("k1", "v1", 100L);
        AbstractComponentTracker.Entry<String> e2 = new AbstractComponentTracker.Entry<>("k1", "v1", 200L);
        AbstractComponentTracker.Entry<String> e3 = new AbstractComponentTracker.Entry<>("k2", "v1", 100L);

        // Equality is based on key and component only, not on timestamp.
        assertEquals(e1, e2);
        assertNotEquals(e1, e3);
        assertEquals(e1.hashCode(), e2.hashCode());
        assertNotEquals(e1.hashCode(), e3.hashCode());

        // toString must contain key and component.
        assertTrue(e1.toString().contains("k1"));
        assertTrue(e1.toString().contains("v1"));
    }
}
