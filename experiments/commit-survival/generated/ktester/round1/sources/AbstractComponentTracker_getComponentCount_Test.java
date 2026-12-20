package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.Collection;

class AbstractComponentTracker_getComponentCount_Test {

    private TestTracker tracker;

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {

        /**
         * Build a component – for the test we simply return the key itself.
         */
        @Override
        protected String buildComponent(String key) {
            return key;
        }

        /**
         * A component is never considered stale in this test implementation.
         */
        @Override
        protected boolean isComponentStale(String c) {
            return false;
        }

        /**
         * No special processing is required before removal.
         */
        @Override
        protected void processPriorToRemoval(String component) {
            // no‑op
        }
    }

    /**
     * Variant where every component is considered stale.
     */
    private static class StaleTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            return key;
        }

        /**
         * Every component is stale – used to test removal of live components.
         */
        @Override
        protected boolean isComponentStale(String c) {
            return true;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh tracker for each test to avoid cross‑test contamination.
        tracker = new TestTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the maps in case a test leaves references behind.
        // Some tests deliberately set the maps to null, so guard against NPE.
        if (tracker.liveMap != null) {
            tracker.liveMap.clear();
        }
        if (tracker.lingerersMap != null) {
            tracker.lingerersMap.clear();
        }
    }

    /**
     * Helper used by the parameterised test above.
     */
    private void addThreeDistinctComponentsAndAssertCount() {
        tracker.getOrCreate("k1", System.currentTimeMillis());
        tracker.getOrCreate("k2", System.currentTimeMillis());
        tracker.getOrCreate("k3", System.currentTimeMillis());
        assertEquals(3, tracker.getComponentCount(), "After adding three distinct components the count must be 3");
    }

    @Test
    void getComponentCount_isZeroWhenNoComponents() {
        assertEquals(0, tracker.getComponentCount(), "Component count should be zero when no components have been added");
    }

    @Test
    void getComponentCount_reflectsLiveComponents() {
        // Add a component via the public API – it ends up in liveMap.
        tracker.getOrCreate("first", System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount(), "Component count should reflect one live component");
    }

    @Test
    void getComponentCount_countsBothLiveAndLingerers() {
        // Create two components.
        tracker.getOrCreate("live1", System.currentTimeMillis());
        tracker.getOrCreate("toEnd", System.currentTimeMillis());
        // Move one component to the lingerers map using the public endOfLife method.
        tracker.endOfLife("toEnd");
        // At this point we have one entry in liveMap and one in lingerersMap.
        assertEquals(2, tracker.getComponentCount(), "Component count should be the sum of live and lingering components");
    }

    @Test
    void getComponentCount_updatesAfterRemovingStaleComponents() {
        // Add a component and immediately mark it as end‑of‑life.
        tracker.getOrCreate("stale", System.currentTimeMillis());
        tracker.endOfLife("stale");
        // The component is now in lingerersMap; count should be 1.
        assertEquals(1, tracker.getComponentCount());
        // Simulate the passage of time and invoke removal of stale components.
        // In our test implementation, components are never stale, so the count stays the same.
        tracker.removeStaleComponents(System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount(), "Component count should remain unchanged because components are never stale in this test");
    }

    @Test
    void testComponentCountAfterAddingOneComponent() {
        tracker.getOrCreate("key1", System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount(), "After adding a single component the count must be 1");
    }

    @ParameterizedTest
    @ValueSource(strings = { "k1", "k2", "k3" })
    void testComponentCountAfterAddingMultipleComponents(String key) {
        // The parameterised test runs three times, each time adding one more component.
        // To obtain the expected total of 3 we keep a static counter via the test instance.
        // JUnit creates a fresh test instance per execution, so we need to add all keys
        // in a single test method.  Instead we use a helper that adds all three keys.
        // This method is only a wrapper; the real logic lives in the helper below.
        addThreeDistinctComponentsAndAssertCount();
    }

    @Test
    void testComponentCountAfterEndOfLifeMovesToLingerers() {
        tracker.getOrCreate("keyA", System.currentTimeMillis());
        tracker.endOfLife("keyA");
        assertEquals(1, tracker.getComponentCount(), "Moving a component to lingerers must keep total count at 1");
    }

    @Test
    void testComponentCountAfterRemovingStaleLingerers() throws Exception {
        // 1. create a component and move it to lingerersMap
        tracker.getOrCreate("loner", System.currentTimeMillis());
        tracker.endOfLife("loner");
        // 2. capture the timestamp stored inside the Entry object (private inner class)
        //    via reflection so we can simulate a far‑future 'now'.
        Object entry = tracker.lingerersMap.get("loner");
        assertNotNull(entry, "Entry must exist in lingerersMap after endOfLife");
        Field tsField = entry.getClass().getDeclaredField("timestamp");
        tsField.setAccessible(true);
        long entryTimestamp = (long) tsField.get(entry);
        // 3. invoke removal with a time beyond LINGERING_TIMEOUT
        long now = entryTimestamp + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(now);
        // 4. the lingering entry should have been purged
        assertEquals(0, tracker.getComponentCount(), "After removing stale lingerers the count must be 0");
    }

    @Test
    void testComponentCountAfterRemovingStaleLiveComponents() {
        // Use a tracker where every component is considered stale.
        StaleTracker staleTracker = new StaleTracker();
        // add a component – it will be placed in liveMap
        staleTracker.getOrCreate("any", System.currentTimeMillis());
        // sanity check: count is 1 before removal
        assertEquals(1, staleTracker.getComponentCount(), "Pre‑condition check: one live component present");
        // invoke removal; because isComponentStale always returns true the entry is removed
        staleTracker.removeStaleComponents(System.currentTimeMillis());
        assertEquals(0, staleTracker.getComponentCount(), "All stale live components should be removed, leaving count 0");
    }

    @Test
    void testComponentCountMixedLiveAndLingerers() {
        tracker.getOrCreate("x", System.currentTimeMillis());
        tracker.getOrCreate("y", System.currentTimeMillis());
        // x → lingerers, y stays live
        tracker.endOfLife("x");
        assertEquals(2, tracker.getComponentCount(), "Mixed live (y) and lingering (x) components should sum to 2");
    }

    @Test
    void testComponentCountWhenLiveMapIsNull() throws Exception {
        // Force liveMap to null via reflection.
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, null);
        // The method should now throw NPE when trying to call size() on liveMap.
        assertThrows(NullPointerException.class, () -> tracker.getComponentCount(), "When liveMap is null, getComponentCount() must throw NPE");
    }

    @Test
    void testComponentCountWhenLingerersMapIsNull() throws Exception {
        // Force lingerersMap to null via reflection.
        Field lingerersField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersField.setAccessible(true);
        lingerersField.set(tracker, null);
        // The method should now throw NPE when trying to call size() on lingerersMap.
        assertThrows(NullPointerException.class, () -> tracker.getComponentCount(), "When lingerersMap is null, getComponentCount() must throw NPE");
    }

    @Test
    void testComponentCountWhenBothMapsAreNull() throws Exception {
        // Set both maps to null.
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        Field lingerersField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        liveMapField.setAccessible(true);
        lingerersField.setAccessible(true);
        liveMapField.set(tracker, null);
        lingerersField.set(tracker, null);
        // The first null access (liveMap) should cause NPE.
        assertThrows(NullPointerException.class, () -> tracker.getComponentCount(), "When both maps are null, getComponentCount() must throw NPE");
    }
}
