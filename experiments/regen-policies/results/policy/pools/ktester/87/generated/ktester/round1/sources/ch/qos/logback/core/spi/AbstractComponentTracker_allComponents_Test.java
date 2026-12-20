package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_allComponents_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * for testing purposes. The component type is {@link String}.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For the test we simply use the key itself as the component.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale in these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No special processing required for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        tracker = null;
    }

    /**
     * Helper to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = AbstractComponentTracker.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void allComponents_returnsEmptyCollection_whenNoComponentsPresent() {
        // GIVEN – a freshly created tracker with no components
        // WHEN
        Collection<String> all = tracker.allComponents();
        // THEN
        assertNotNull(all, "The returned collection should never be null");
        assertTrue(all.isEmpty(), "The collection should be empty when no components have been added");
    }

    @Test
    void allComponents_returnsLiveAndLingererComponents() {
        // GIVEN – two live components and one component that has been ended (linger)
        long now = System.currentTimeMillis();
        // add two live components
        tracker.getOrCreate("live1", now);
        tracker.getOrCreate("live2", now);
        // add a component that will be moved to lingerers map
        tracker.getOrCreate("linger1", now);
        // moves the entry to lingerersMap
        tracker.endOfLife("linger1");
        // WHEN
        Collection<String> all = tracker.allComponents();
        // THEN
        assertNotNull(all, "The returned collection should never be null");
        assertEquals(3, all.size(), "There should be exactly three components returned");
        assertTrue(all.contains("live1"), "Live component 'live1' should be present");
        assertTrue(all.contains("live2"), "Live component 'live2' should be present");
        assertTrue(all.contains("linger1"), "Lingerer component 'linger1' should be present");
    }

    /**
     * Helper to obtain the liveMap field (used for direct population).
     */
//     @SuppressWarnings("unchecked")
//     private static LinkedHashMap<String, AbstractComponentTracker.Entry<String>> getLiveMap(AbstractComponentTracker<String> tracker) throws Exception {
//         Field f = AbstractComponentTracker.class.getDeclaredField("liveMap");
//         f.setAccessible(true);
//         return (LinkedHashMap<String, Object>) f.get(tracker);
//     }

    /**
     * Helper to obtain the lingerersMap field (used for direct population).
     */
//     @SuppressWarnings("unchecked")
//     private static LinkedHashMap<String, AbstractComponentTracker.Entry<String>> getLingerersMap(AbstractComponentTracker<String> tracker) throws Exception {
//         Field f = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
//         f.setAccessible(true);
//         return (LinkedHashMap<String, Object>) f.get(tracker);
//     }

    /**
     * Create an {@link AbstractComponentTracker.Entry} instance via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static AbstractComponentTracker.Entry<String> makeEntry(String component) throws Exception {
//         // The Entry class is a private static inner class; instantiate via reflection.
//         Class<?> entryCls = Class.forName("ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
//         Object entry = entryCls.getDeclaredConstructor().newInstance();
//         Field compField = entryCls.getDeclaredField("component");
//         compField.setAccessible(true);
//         compField.set(entry, component);
//         return entry;
//     }

    @Test
    void allComponents_emptyMaps_returnsEmptyCollection() throws Exception {
        // Both maps are already empty after construction – just verify behaviour.
        Collection<String> result = tracker.allComponents();
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result must be empty when both maps are empty");
    }

    @Test
    void allComponents_onlyLiveMapEntries_returnsLiveComponentsInOrder() throws Exception {
        // Populate liveMap directly to avoid any side‑effects of getOrCreate (access‑order).
        LinkedHashMap<String, Object> liveMap = getLiveMap(tracker);
        liveMap.put("A", makeEntry("A"));
        liveMap.put("B", makeEntry("B"));
        liveMap.put("C", makeEntry("C"));
        Collection<String> result = tracker.allComponents();
        assertEquals(Arrays.asList("A", "B", "C"), new ArrayList<>(result), "Live components must be returned in the insertion order of liveMap");
    }

    @Test
    void allComponents_onlyLingerersMapEntries_returnsLingererComponentsInOrder() throws Exception {
        LinkedHashMap<String, Object> lingerMap = getLingerersMap(tracker);
        lingerMap.put("X", makeEntry("X"));
        lingerMap.put("Y", makeEntry("Y"));
        Collection<String> result = tracker.allComponents();
        assertEquals(Arrays.asList("X", "Y"), new ArrayList<>(result), "Lingerer components must be returned in the insertion order of lingerersMap");
    }

    @Test
    void allComponents_bothMapsEntries_returnsLiveThenLingererInOrder() throws Exception {
        LinkedHashMap<String, Object> liveMap = getLiveMap(tracker);
        LinkedHashMap<String, Object> lingerMap = getLingerersMap(tracker);
        liveMap.put("L1", makeEntry("L1"));
        liveMap.put("L2", makeEntry("L2"));
        lingerMap.put("R1", makeEntry("R1"));
        lingerMap.put("R2", makeEntry("R2"));
        lingerMap.put("R3", makeEntry("R3"));
        Collection<String> result = tracker.allComponents();
        List<String> expected = Arrays.asList("L1", "L2", "R1", "R2", "R3");
        assertEquals(expected, new ArrayList<>(result), "Result must contain live components first followed by lingerer components, each respecting map order");
    }

    @Test
    void allComponents_returnedCollectionIsIndependentFromInternalState() {
        // Populate tracker via public API (simpler and more realistic).
        long now = System.currentTimeMillis();
        tracker.getOrCreate("alpha", now);
        tracker.getOrCreate("beta", now);
        // First call – capture the returned collection.
        Collection<String> first = tracker.allComponents();
        assertEquals(2, first.size());
        // Mutate the returned collection.
        if (first instanceof List) {
            ((List<String>) first).remove("alpha");
        } else {
            // Force a mutable copy for the purpose of the test.
            List<String> mutable = new ArrayList<>(first);
            mutable.remove("alpha");
            first = mutable;
        }
        // Second call – should still contain both components.
        Collection<String> second = tracker.allComponents();
        assertEquals(2, second.size(), "Internal state must not be affected by modifications to the previously returned collection");
        assertTrue(second.containsAll(Arrays.asList("alpha", "beta")), "Both 'alpha' and 'beta' must still be present after external modification");
    }

    @Test
    void allComponents_concurrentModification_throwsConcurrentModificationException() throws Exception {
        // Populate liveMap with many entries to increase iteration time.
        LinkedHashMap<String, Object> liveMap = getLiveMap(tracker);
        for (int i = 0; i < 10_000; i++) {
            liveMap.put("k" + i, makeEntry("v" + i));
        }
        // Latch to start removal while iteration is in progress.
        CountDownLatch startIterating = new CountDownLatch(1);
        CountDownLatch removalDone = new CountDownLatch(1);
        // Thread that will remove an entry after the iterator has started.
        Thread remover = new Thread(() -> {
            try {
                // wait until the main thread signals iteration start
                startIterating.await();
                // Remove a key that is guaranteed to be present.
                liveMap.remove("k0");
            } catch (InterruptedException ignored) {
            } finally {
                removalDone.countDown();
            }
        });
        remover.start();
        // Signal that iteration is about to start.
        startIterating.countDown();
        // Expect a ConcurrentModificationException (or at least that the exception propagates)
        assertThrows(ConcurrentModificationException.class, () -> tracker.allComponents(), "Concurrent modification of liveMap during iteration should cause ConcurrentModificationException");
        // Ensure remover thread finishes before test ends.
        removalDone.await();
    }

    @Test
    void allComponents_nullLiveMap_throwsNullPointerException() throws Exception {
        // Force liveMap to null via reflection.
        setField(tracker, "liveMap", null);
        assertThrows(NullPointerException.class, () -> tracker.allComponents(), "Calling allComponents when liveMap is null must throw NullPointerException");
    }

    @Test
    void allComponents_nullLingerersMap_throwsNullPointerException() throws Exception {
        // Force lingerersMap to null via reflection.
        setField(tracker, "lingerersMap", null);
        assertThrows(NullPointerException.class, () -> tracker.allComponents(), "Calling allComponents when lingerersMap is null must throw NullPointerException");
    }
}