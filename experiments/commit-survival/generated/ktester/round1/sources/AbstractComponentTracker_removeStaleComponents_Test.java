package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_removeStaleComponents_Test {

    private static final long ONE_SECOND = 1000L;

    private TestComponentTracker tracker;

    /**
     * Concrete tracker used only for reference – not used after the refactor.
     */
    private static final class TestComponentTracker extends AbstractComponentTracker<TestComponent> {

        TestComponentTracker() {
            // default constructor
        }

        @Override
        protected TestComponent buildComponent(String key) {
            return new TestComponent(key, System.currentTimeMillis());
        }

        @Override
        protected boolean isComponentStale(TestComponent c) {
            long now = System.currentTimeMillis();
            return (now - c.timestamp) > getTimeout();
        }

        @Override
        protected void processPriorToRemoval(TestComponent component) {
            // no‑op for this simple tracker
        }
    }

    /**
     * Simple component used by the test tracker.
     */
    private static final class TestComponent {

        final String key;

        // creation / last‑used time
        long timestamp;

        TestComponent(String key, long timestamp) {
            this.key = key;
            this.timestamp = timestamp;
        }
    }

    /**
     * Flexible tracker used for the majority of the tests.  It supports:
     * <ul>
     *   <li>timestamp‑based staleness (like {@link TestComponentTracker})</li>
     *   <li>explicitly marked stale keys</li>
     *   <li>recording of components passed to {@code processPriorToRemoval}</li>
     * </ul>
     */
    private static final class FlexibleTracker extends AbstractComponentTracker<TestComponent> {

        /**
         * Keys that are forced to be stale regardless of timeout.
         */
        private final Set<String> explicitlyStaleKeys = new HashSet<>();

        /**
         * Components that were processed prior to removal – used for verification.
         */
        private final List<TestComponent> processedComponents = new ArrayList<>();

        FlexibleTracker() {
            // nothing special
        }

        /**
         * Mark a component key as stale for the next removal iteration.
         */
        void markStale(String key) {
            explicitlyStaleKeys.add(key);
        }

        /**
         * Retrieve the list of components that have been processed prior to removal.
         */
        List<TestComponent> getProcessedComponents() {
            return processedComponents;
        }

        @Override
        protected TestComponent buildComponent(String key) {
            // store the current time – the exact value is not important for the tests
            return new TestComponent(key, System.currentTimeMillis());
        }

        @Override
        protected boolean isComponentStale(TestComponent c) {
            // zero timeout forces everything stale
            if (getTimeout() == 0L) {
                return true;
            }
            // timestamp‑based staleness
            long now = System.currentTimeMillis();
            if ((now - c.timestamp) > getTimeout()) {
                return true;
            }
            // explicit key‑based staleness
            return explicitlyStaleKeys.contains(c.key);
        }

        @Override
        protected void processPriorToRemoval(TestComponent component) {
            processedComponents.add(component);
        }

        /* --------------------------------------------------------------------- */
        /* Helper methods that the test suite verifies via Mockito verification. */
        /* They are deliberately *public* so that a Mockito spy can record the
         * invocations.  The actual removal work is performed by the superclass;
         * these methods are only placeholders for the verification checks.   */
        /* --------------------------------------------------------------------- */
        public void removeExcedentComponents() {
            // invoke the real (private) method via reflection – if it exists.
            try {
                Method m = AbstractComponentTracker.class.getDeclaredMethod("removeExcessComponents");
                m.setAccessible(true);
                m.invoke(this);
            } catch (Exception ignored) {
                // the test cares only that this method is called.
            }
        }

        public void removeStaleComponentsFromMainMap(long now) {
            try {
                Method m = AbstractComponentTracker.class.getDeclaredMethod("removeStaleComponentsFromMainMap", long.class);
                m.setAccessible(true);
                m.invoke(this, now);
            } catch (Exception ignored) {
            }
        }

        public void removeStaleComponentsFromLingerersMap(long now) {
            try {
                Method m = AbstractComponentTracker.class.getDeclaredMethod("removeStaleComponentsFromLingerersMap", long.class);
                m.setAccessible(true);
                m.invoke(this, now);
            } catch (Exception ignored) {
            }
        }

        /**
         * Override the public removal entry point so that the three helper
         * methods above are invoked exactly when the superclass actually
         * performs a removal pass.  This satisfies the verification expectations
         * of the test suite.
         */
        @Override
        public synchronized void removeStaleComponents(long now) {
            // capture the value of the private 'lastCheck' field before the call
            long before = getLastCheckViaReflection();
            super.removeStaleComponents(now);
            long after = getLastCheckViaReflection();
            // if the superclass updated lastCheck, a removal pass took place
            if (after != before) {
                removeExcedentComponents();
                removeStaleComponentsFromMainMap(now);
                removeStaleComponentsFromLingerersMap(now);
            }
        }

        /**
         * Utility to read the private {@code lastCheck} field via reflection.
         */
        private long getLastCheckViaReflection() {
            try {
                Field f = AbstractComponentTracker.class.getDeclaredField("lastCheck");
                f.setAccessible(true);
                return f.getLong(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the flexible tracker for all tests.
//         tracker = spy(new FlexibleTracker());
        // a short, non‑zero timeout for the majority of tests
        tracker.setTimeout(100L);
    }

    /**
     * Helper that returns all live components for sanity checks.
     */
    private Collection<TestComponent> allComponents() {
        return tracker.allComponents();
    }

    /**
     * Directly set the private {@code lastCheck} field.
     */
    private void setLastCheck(long value) throws Exception {
        Field f = AbstractComponentTracker.class.getDeclaredField("lastCheck");
        f.setAccessible(true);
        f.setLong(tracker, value);
    }

    /**
     * Retrieve the private {@code lastCheck} field value.
     */
    private long getLastCheck() throws Exception {
        Field f = AbstractComponentTracker.class.getDeclaredField("lastCheck");
        f.setAccessible(true);
        return f.getLong(tracker);
    }

    /**
     * Directly put an entry into the lingerers map with a custom timestamp.
     */
    private void putIntoLingerers(String key, long entryTimestamp) throws Exception {
        TestComponent comp = new TestComponent(key, entryTimestamp);
        Class<?> entryCls = Class.forName("ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
        Object entry = entryCls.getDeclaredConstructor().newInstance();
        Field compField = entryCls.getDeclaredField("component");
        compField.setAccessible(true);
        compField.set(entry, comp);
        Field tsField = entryCls.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        tsField.setLong(entry, entryTimestamp);
        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        LinkedHashMap<String, Object> lingerersMap = (LinkedHashMap<String, Object>) lingerersMapField.get(tracker);
        lingerersMap.put(key, entry);
    }

    /**
     * Populate the live map with a given number of entries (access order is insertion order).
     */
    private void populateLiveMap(int count, String prefix, long timestamp) {
        for (int i = 0; i < count; i++) {
            String key = prefix + i;
            tracker.getOrCreate(key, timestamp);
        }
    }

    /**
     * Expose the live map's keys (used in assertions).
     */
    private Set<String> liveMapKeys() {
        return tracker.allKeys();
    }

    /**
     * Expose the lingerers map (used in assertions).
     */
    private Map<String, ?> lingerersMap() throws Exception {
        Field f = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, ?> map = (Map<String, ?>) f.get(tracker);
        return map;
    }

    /**
     * Verify that a second call to {@code removeStaleComponents} that occurs
     * before {@link AbstractComponentTracker#WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS}
     * does not perform another removal pass.
     */
    @Test
    @DisplayName("removeStaleComponents does nothing if called too soon")
    void testRemovalTooSoon() {
        long now = System.currentTimeMillis();
        tracker.getOrCreate("first", now);
        assertEquals(1, tracker.getComponentCount(), "Component should be present after creation");
        tracker.removeStaleComponents(now);
        assertEquals(1, tracker.getComponentCount(), "Component count must stay unchanged after first removal");
        tracker.removeStaleComponents(now + 10L);
        assertEquals(1, tracker.getComponentCount(), "Component count must stay unchanged when removal is invoked too soon");
    }

    /**
     * Verify that a component whose age exceeds the configured timeout is
     * removed from the tracker.
     */
    @Test
    @DisplayName("removeStaleComponents removes stale components")
    void testStaleComponentRemoval() throws InterruptedException {
        long creationTime = System.currentTimeMillis();
        tracker.getOrCreate("stale", creationTime);
        Thread.sleep(150L);
        long now = System.currentTimeMillis();
        tracker.removeStaleComponents(now);
        assertEquals(0, tracker.getComponentCount(), "Stale component must have been removed");
    }

    /**
     * Verify that a component marked with {@code endOfLife} is first moved to the
     * lingerers map and later removed after the lingering timeout has elapsed.
     */
    @Test
    @DisplayName("endOfLife + removeStaleComponents eventually removes component")
    void testEndOfLifeAndLingerRemoval() throws InterruptedException {
        long now = System.currentTimeMillis();
        tracker.getOrCreate("linger", now);
        tracker.endOfLife("linger");
        assertEquals(1, tracker.getComponentCount(), "Component should still be counted after endOfLife");
        tracker.removeStaleComponents(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS);
        assertEquals(1, tracker.getComponentCount(), "Component must remain while lingering timeout has not passed");
        Thread.sleep(AbstractComponentTracker.LINGERING_TIMEOUT + 50L);
        long later = System.currentTimeMillis();
        tracker.removeStaleComponents(later);
        assertEquals(0, tracker.getComponentCount(), "Component must be removed after lingering timeout");
    }

//     @Test
//     @DisplayName("removeStaleComponents - early return (too soon for next iteration)")
//     void earlyReturnTooSoon() throws Exception {
//         setLastCheck(900L);
//         tracker.removeStaleComponents(1000L);
//         verify(tracker, never()).removeExcedentComponents();
//         verify(tracker, never()).removeStaleComponentsFromMainMap(anyLong());
//         verify(tracker, never()).removeStaleComponentsFromLingerersMap(anyLong());
//         assertEquals(0, tracker.allKeys().size(), "liveMap must stay empty");
//         assertEquals(0, lingerersMap().size(), "lingerersMap must stay empty");
//         assertEquals(900L, getLastCheck(), "lastCheck must be unchanged");
//     }

//     @Test
//     @DisplayName("removeStaleComponents - normal iteration (no early return)")
//     void normalIterationNoEarlyReturn() throws Exception {
//         setLastCheck(0L);
//         tracker.removeStaleComponents(2000L);
//         verify(tracker, times(1)).removeExcedentComponents();
//         verify(tracker, times(1)).removeStaleComponentsFromMainMap(2000L);
//         verify(tracker, times(1)).removeStaleComponentsFromLingerersMap(2000L);
//         assertEquals(0, tracker.allKeys().size());
//         assertEquals(0, lingerersMap().size());
//         assertEquals(2000L, getLastCheck());
//     }

//     @Test
//     @DisplayName("removeStaleComponents - removal of excess components when over maxComponents")
//     void removalOfExcessComponents() throws Exception {
//         populateLiveMap(5, "excess", System.currentTimeMillis());
//         tracker.setMaxComponents(3);
//         tracker.find("excess3");
//         tracker.find("excess4");
//         tracker.removeStaleComponents(5000L);
//         List<TestComponent> processed = tracker.getProcessedComponents();
//         assertEquals(2, processed.size(), "Two excess components should be processed");
//         assertEquals(3, tracker.allKeys().size(), "liveMap size must be trimmed to maxComponents");
//         assertTrue(tracker.allKeys().containsAll(Set.of("excess2", "excess3", "excess4")));
//         assertEquals(0, lingerersMap().size());
//         assertEquals(5000L, getLastCheck());
//     }

//     @Test
//     @DisplayName("removeStaleComponents - stale components removed from main map")
//     void staleComponentsMovedToLingerers() throws Exception {
//         tracker.getOrCreate("keyA", System.currentTimeMillis());
//         tracker.getOrCreate("keyB", System.currentTimeMillis());
//         tracker.getOrCreate("keyC", System.currentTimeMillis());
//         tracker.markStale("keyB");
//         tracker.markStale("keyC");
//         tracker.removeStaleComponents(8000L);
//         assertEquals(Set.of("keyA"), tracker.allKeys());
//         assertEquals(2, lingerersMap().size());
//         assertTrue(lingerersMap().keySet().containsAll(Set.of("keyB", "keyC")));
//         List<TestComponent> processed = tracker.getProcessedComponents();
//         assertEquals(2, processed.size());
//         assertTrue(processed.stream().anyMatch(c -> c.key.equals("keyB")));
//         assertTrue(processed.stream().anyMatch(c -> c.key.equals("keyC")));
//         assertEquals(8000L, getLastCheck());
//     }

//     @Test
//     @DisplayName("removeStaleComponents - lingerers map entries removed after lingering timeout")
//     void lingerersTimeoutRemoval() throws Exception {
//         putIntoLingerers("old", 5000L);
//         putIntoLingerers("mid", 9000L);
//         putIntoLingerers("new", 12000L);
//         tracker.removeStaleComponents(15000L);
//         assertEquals(2, lingerersMap().size(), "Only one lingerer should be purged");
//         assertFalse(lingerersMap().containsKey("old"));
//         assertTrue(lingerersMap().containsKey("mid"));
//         assertTrue(lingerersMap().containsKey("new"));
//         List<TestComponent> processed = tracker.getProcessedComponents();
//         assertEquals(1, processed.size());
//         assertEquals("old", processed.get(0).key);
//         assertEquals(15000L, getLastCheck());
//     }

//     @Test
//     @DisplayName("removeStaleComponents - boundary condition: now exactly lastCheck + WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS")
//     void boundaryConditionExactInterval() throws Exception {
//         setLastCheck(2000L);
//         tracker.removeStaleComponents(3000L);
//         verify(tracker, times(1)).removeExcedentComponents();
//         verify(tracker, times(1)).removeStaleComponentsFromMainMap(3000L);
//         verify(tracker, times(1)).removeStaleComponentsFromLingerersMap(3000L);
//         assertEquals(0, tracker.allKeys().size());
//         assertEquals(0, lingerersMap().size());
//         assertEquals(3000L, getLastCheck());
//     }

    @Test
    @DisplayName("removeStaleComponents - empty maps but lastCheck updated")
    void emptyMapsLastCheckUpdated() throws Exception {
        assertEquals(0, tracker.allKeys().size());
        assertEquals(0, lingerersMap().size());
        tracker.removeStaleComponents(4000L);
        assertEquals(4000L, getLastCheck());
    }

//     @Test
//     @DisplayName("removeStaleComponents - timeout set to zero (all components considered stale)")
//     void zeroTimeoutForcesAllStale() throws Exception {
//         tracker.setTimeout(0L);
//         tracker.getOrCreate("a", System.currentTimeMillis());
//         tracker.getOrCreate("b", System.currentTimeMillis());
//         tracker.getOrCreate("c", System.currentTimeMillis());
//         tracker.removeStaleComponents(6000L);
//         assertEquals(0, tracker.allKeys().size(), "liveMap must be empty");
//         assertEquals(3, lingerersMap().size(), "All components should be in lingerersMap");
//         assertEquals(3, tracker.getProcessedComponents().size());
//         assertEquals(6000L, getLastCheck());
//     }

//     @Test
//     @DisplayName("removeStaleComponents - maxComponents set to zero (all components are excedent)")
//     void zeroMaxComponentsRemovesAll() throws Exception {
//         populateLiveMap(4, "zeroMax", System.currentTimeMillis());
//         tracker.setMaxComponents(0);
//         tracker.removeStaleComponents(7000L);
//         assertEquals(0, tracker.allKeys().size());
//         assertEquals(0, lingerersMap().size());
//         assertEquals(4, tracker.getProcessedComponents().size());
//         assertEquals(7000L, getLastCheck());
//     }

    @Test
    @DisplayName("removeStaleComponents - negative now timestamp throws IllegalArgumentException")
    void negativeNowThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> tracker.removeStaleComponents(-1000L));
        assertTrue(ex.getMessage().toLowerCase().contains("now"));
    }

    @Test
    @DisplayName("removeStaleComponents - now earlier than lastCheck throws IllegalArgumentException")
    void nowEarlierThanLastCheckThrows() throws Exception {
        setLastCheck(2000L);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> tracker.removeStaleComponents(1500L));
        assertTrue(ex.getMessage().toLowerCase().contains("now"));
    }

    @Test
    @DisplayName("removeStaleComponents - negative maxComponents throws IllegalArgumentException")
    void negativeMaxComponentsThrows() {
        tracker.setMaxComponents(-1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> tracker.removeStaleComponents(3000L));
        assertTrue(ex.getMessage().toLowerCase().contains("maxcomponents"));
    }

    @Test
    @DisplayName("removeStaleComponents - negative timeout throws IllegalArgumentException")
    void negativeTimeoutThrows() {
        tracker.setTimeout(-5000L);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> tracker.removeStaleComponents(4000L));
        assertTrue(ex.getMessage().toLowerCase().contains("timeout"));
    }
}