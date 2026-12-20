package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_getComponentCount_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For the purpose of the test the component is just the key itself.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // By default nothing is stale – overridden in a specific test subclass.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No side‑effects required for the test.
        }
    }

    /**
     * Subclass that treats a component named "stale" as stale.
     */
    private static class StaleAwareTracker extends TestComponentTracker {

        @Override
        protected boolean isComponentStale(String c) {
            return "stale".equals(c);
        }
    }

    private static class ArgumentsHolder {

        final String group;

        final int expected;

        final String description;

        ArgumentsHolder(String group, int expected, String description) {
            this.group = group;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return group;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple tracker.
        tracker = null;
    }

    private static Stream<ArgumentsHolder> emptyMapsProvider() {
        return Stream.of(new ArgumentsHolder("testGetComponentCount_EmptyMaps", 0, "When no components have been added, both liveMap and lingerersMap are empty, so getComponentCount() should return 0."));
    }

    private static Stream<ArgumentsHolder> singleLiveProvider() {
        return Stream.of(new ArgumentsHolder("testGetComponentCount_SingleLiveComponent", 1, "Add a single live component via getOrCreate(). The component resides in liveMap, lingerersMap stays empty, therefore the count should be 1."));
    }

    private static Stream<ArgumentsHolder> singleLingererProvider() {
        return Stream.of(new ArgumentsHolder("testGetComponentCount_SingleLingererComponent", 1, "Create a live component, then call endOfLife(key) to move it to lingerersMap. The total number of tracked components (live + lingerers) remains 1."));
    }

    private static Stream<ArgumentsHolder> multipleMixedProvider() {
        return Stream.of(new ArgumentsHolder("testGetComponentCount_MultipleLiveAndLingererComponents", 5, "Add three live components and two lingerers (by ending life of two of the live components). liveMap size = 3, lingerersMap size = 2, total count should be 5."));
    }

    @Test
    void getComponentCount_whenNoComponents_returnsZero() {
        // given – a freshly created tracker (already set up in @BeforeEach)
        // when
        int count = tracker.getComponentCount();
        // then
        assertEquals(0, count, "Component count should be zero when no components are tracked");
    }

    @Test
    void getComponentCount_withLiveComponents_countsOnlyLive() {
        // given
        long now = System.currentTimeMillis();
        tracker.getOrCreate("first", now);
        tracker.getOrCreate("second", now);
        // when
        int count = tracker.getComponentCount();
        // then
        assertEquals(2, count, "Component count should reflect only live components");
    }

    @Test
    void getComponentCount_withLingerers_countsOnlyLingerers() {
        // given
        long now = System.currentTimeMillis();
        tracker.getOrCreate("alpha", now);
        // moves the entry to lingerersMap
        tracker.endOfLife("alpha");
        // when
        int count = tracker.getComponentCount();
        // then
        assertEquals(1, count, "Component count should reflect only lingerer components");
    }

    @Test
    void getComponentCount_withMixedComponents_countsBoth() {
        // given
        long now = System.currentTimeMillis();
        // live components
        tracker.getOrCreate("live1", now);
        tracker.getOrCreate("live2", now);
        // lingerer component
        tracker.getOrCreate("linger", now);
        tracker.endOfLife("linger");
        // when
        int count = tracker.getComponentCount();
        // then
        assertEquals(3, count, "Component count should be the sum of live and lingerer components");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource({ "emptyMapsProvider", "singleLiveProvider", "singleLingererProvider", "multipleMixedProvider" })
    void getComponentCount_parameterised(ArgumentsHolder holder) {
        // given
        long now = System.currentTimeMillis();
        switch(holder.group) {
            case "testGetComponentCount_EmptyMaps":
                // nothing to add
                break;
            case "testGetComponentCount_SingleLiveComponent":
                tracker.getOrCreate("onlyLive", now);
                break;
            case "testGetComponentCount_SingleLingererComponent":
                tracker.getOrCreate("onlyLinger", now);
                tracker.endOfLife("onlyLinger");
                break;
            case "testGetComponentCount_MultipleLiveAndLingererComponents":
                // three live components
                tracker.getOrCreate("liveA", now);
                tracker.getOrCreate("liveB", now);
                tracker.getOrCreate("liveC", now);
                // two lingerers
                tracker.getOrCreate("lingerX", now);
                tracker.endOfLife("lingerX");
                tracker.getOrCreate("lingerY", now);
                tracker.endOfLife("lingerY");
                break;
            default:
                fail("Unexpected test group: " + holder.group);
        }
        // when
        int count = tracker.getComponentCount();
        // then
        assertEquals(holder.expected, count, holder.description);
    }

    @Test
    void getComponentCount_AfterLingererTimeoutRemoval_returnsZero() {
        // given – create a component and move it to lingerersMap
        long creation = System.currentTimeMillis();
        tracker.getOrCreate("temp", creation);
        tracker.endOfLife("temp");
        // ensure the component is indeed counted before removal
        assertEquals(1, tracker.getComponentCount(), "Pre‑condition: count must be 1 before timeout removal");
        // when – advance time beyond LINGERING_TIMEOUT and invoke removal
        long now = creation + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(now);
        // then – both maps should be empty
        assertEquals(0, tracker.getComponentCount(), "After timeout removal, lingerer should be evicted and count becomes 0");
    }

    @Test
    void getComponentCount_AfterLiveComponentStaleRemoval_returnsZero() {
        // given – use a tracker that marks "stale" as stale
        tracker = new StaleAwareTracker();
        long now = System.currentTimeMillis();
        // this component will be considered stale
        tracker.getOrCreate("stale", now);
        // not stale
        tracker.getOrCreate("fresh", now);
        // sanity check
        assertEquals(2, tracker.getComponentCount(), "Pre‑condition: two components should be present");
        // when – invoke removal (timestamp does not matter for live stale check)
        tracker.removeStaleComponents(now);
        // then – only the non‑stale component remains
        assertEquals(1, tracker.getComponentCount(), "Only the non‑stale component should remain after removal");
        assertTrue(tracker.allKeys().contains("fresh"), "The remaining component should be the one that is not stale");
    }

    @Test
    void getComponentCount_NullLiveMap_throwsNullPointerException() throws Exception {
        // given – force liveMap to null via reflection
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, null);
        // when / then
        assertThrows(NullPointerException.class, tracker::getComponentCount, "Calling getComponentCount when liveMap is null should throw NPE");
    }

    @Test
    void getComponentCount_NullLingerersMap_throwsNullPointerException() throws Exception {
        // given – force lingerersMap to null via reflection
        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        lingerersMapField.set(tracker, null);
        // when / then
        assertThrows(NullPointerException.class, tracker::getComponentCount, "Calling getComponentCount when lingerersMap is null should throw NPE");
    }
}
