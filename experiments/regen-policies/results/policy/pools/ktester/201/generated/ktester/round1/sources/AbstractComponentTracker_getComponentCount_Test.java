package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_getComponentCount_Test {

    /**
     * Concrete tracker used in the tests.
     */
    private TestStringTracker tracker;

    /**
     * Simple concrete subclass of {@link AbstractComponentTracker}.
     */
    private static class TestStringTracker extends AbstractComponentTracker<String> {

        /**
         * No‑op implementation – the component is just the key itself.
         */
        @Override
        protected String buildComponent(String key) {
            return key;
        }

        /**
         * All components are considered fresh for the purpose of these tests.
         */
        @Override
        protected boolean isComponentStale(String c) {
            return false;
        }

        /**
         * No special processing before removal is required.
         */
        @Override
        protected void processPriorToRemoval(String component) {
            // nothing to do
        }

        /**
         * Helper that forces a component into the live map.
         *
         * @param key the component key
         */
        void addToLiveMap(String key) {
            // getOrCreate will place the component into {@code liveMap}
            getOrCreate(key, System.currentTimeMillis());
        }

        /**
         * Helper that forces a component into the lingerers map.
         *
         * @param key the component key
         */
        void addToLingerersMap(String key) {
            // First create the component (live) and then mark it end‑of‑life,
            // which moves it to {@code lingerersMap}.
            addToLiveMap(key);
            endOfLife(key);
        }

        /**
         * Clears both internal maps – useful for test cleanup.
         * <p>
         * The method now guards against {@code null} maps. This is required
         * because some tests deliberately set {@code liveMap} to {@code null}
         * via reflection to verify that {@link AbstractComponentTracker#getComponentCount()}
         * throws a {@link NullPointerException}. Without the null‑checks the
         * {@code @AfterEach} cleanup would itself throw an NPE, causing the
         * test to fail for the wrong reason.
         * </p>
         */
        void clearAll() {
            if (liveMap != null) {
                liveMap.clear();
            }
            if (lingerersMap != null) {
                lingerersMap.clear();
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestStringTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure a clean state for the next test.
        tracker.clearAll();
    }

    @Test
    void getComponentCount_returnsZeroWhenNoComponentsPresent() {
        // GIVEN: a freshly created tracker (both maps are empty)
        // WHEN
        int count = tracker.getComponentCount();
        // THEN
        assertEquals(0, count, "Component count should be 0 when no components are tracked");
    }

    @Test
    void getComponentCount_countsLiveAndLingererComponents() {
        // GIVEN: 3 live components and 2 lingerer components
        tracker.addToLiveMap("live-1");
        tracker.addToLiveMap("live-2");
        tracker.addToLiveMap("live-3");
        tracker.addToLingerersMap("linger-1");
        tracker.addToLingerersMap("linger-2");
        // WHEN
        int count = tracker.getComponentCount();
        // THEN
        assertEquals(5, count, "Component count should equal the sum of live and lingerer components");
    }

    @Test
    void getComponentCount_reflectsChangesAfterRemoval() {
        // GIVEN: 2 live components
        tracker.addToLiveMap("a");
        tracker.addToLiveMap("b");
        // Verify initial count
        assertEquals(2, tracker.getComponentCount(), "Initial count should be 2");
        // WHEN: move one component to lingerers via endOfLife
        tracker.endOfLife("a");
        // THEN: count should still be 2 (1 live + 1 lingerer)
        assertEquals(2, tracker.getComponentCount(), "Count after moving one component to lingerers should remain 2");
    }

    /**
     * getComponentCount_liveOnly
     */
    @Test
    void getComponentCount_countsOnlyLiveComponents() {
        // GIVEN: three live components, no lingerers
        tracker.addToLiveMap("live-1");
        tracker.addToLiveMap("live-2");
        tracker.addToLiveMap("live-3");
        // WHEN
        int count = tracker.getComponentCount();
        // THEN
        assertEquals(3, count, "Component count should equal the number of live components (3)");
    }

    /**
     * getComponentCount_lingerersOnly
     */
    @Test
    void getComponentCount_countsOnlyLingererComponents() {
        // GIVEN: two components that have been moved to the lingerers map
        tracker.addToLingerersMap("linger-1");
        tracker.addToLingerersMap("linger-2");
        // WHEN
        int count = tracker.getComponentCount();
        // THEN
        assertEquals(2, count, "Component count should reflect only the lingerer components (2)");
    }

    /**
     * getComponentCount_afterClear
     */
    @Test
    void getComponentCount_returnsZeroAfterClearAll() {
        // GIVEN: populate both maps
        tracker.addToLiveMap("a");
        tracker.addToLingerersMap("b");
        // sanity check that count is non‑zero before clearing
        assertTrue(tracker.getComponentCount() > 0, "Pre‑condition: count should be > 0");
        // WHEN: clear both internal maps
        tracker.clearAll();
        // THEN
        assertEquals(0, tracker.getComponentCount(), "Component count should be 0 after both maps have been cleared");
    }

    /**
     * getComponentCount_nullLiveMap
     */
    @Test
    void getComponentCount_throwsNPEWhenLiveMapIsNull() throws Exception {
        // GIVEN: force the internal liveMap reference to null via reflection
        java.lang.reflect.Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, null);
        // WHEN / THEN: invoking getComponentCount should raise NullPointerException
        assertThrows(NullPointerException.class, () -> tracker.getComponentCount(), "Calling getComponentCount when liveMap is null should throw NullPointerException");
    }
}
