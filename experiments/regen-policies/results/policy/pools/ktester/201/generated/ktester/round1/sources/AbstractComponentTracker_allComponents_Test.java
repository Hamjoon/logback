package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_allComponents_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker} for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For the test the component is just the key itself.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale for these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No special processing needed.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test.
        tracker = null;
    }

    /**
     * Provides simple scenarios for the parameterized test.
     */
    private Stream<Arguments> provideAllComponentsScenarios() {
        return Stream.of(
                Arguments.of(
                        "Both liveMap and lingerersMap are empty",
                        (Runnable) () -> {
                            // no setup needed – tracker is fresh
                        },
                        List.of()
                ),
                Arguments.of(
                        "liveMap contains A then B",
                        (Runnable) () -> {
                            tracker.getOrCreate("A", System.currentTimeMillis());
                            tracker.getOrCreate("B", System.currentTimeMillis());
                        },
                        List.of("A", "B")
                )
        );
    }

    @Test
    void allComponents_ShouldReturnEmptyCollection_WhenNoComponentsPresent() {
        // Given: a freshly created tracker with no components.
        // When:
        Collection<String> result = tracker.allComponents();
        // Then:
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be empty when no components are tracked");
    }

    @Test
    void allComponents_ShouldReturnAllLiveAndLingererComponents_InCorrectOrder() {
        // Given:
        // 1. Two components are created (liveMap will contain both initially).
        String keyLive = "liveKey";
        String keyLinger = "lingerKey";
        long now = System.currentTimeMillis();
        // lives in liveMap
        tracker.getOrCreate(keyLive, now);
        // lives in liveMap
        tracker.getOrCreate(keyLinger, now);
        // 2. Move one component to the lingerersMap.
        // keyLinger is now in lingerersMap
        tracker.endOfLife(keyLinger);
        // When:
        Collection<String> all = tracker.allComponents();
        // Then:
        assertNotNull(all, "Returned collection must not be null");
        assertEquals(2, all.size(), "Should contain exactly two components");
        // The expected order is: live components first (keyLive), then lingerers (keyLinger).
        List<String> asList = (List<String>) all;
        assertEquals(keyLive, asList.get(0), "First component should be the live one");
        assertEquals(keyLinger, asList.get(1), "Second component should be the lingering one");
    }

    @Test
    void allComponents_ShouldReturnLiveComponentsOnly_InInsertionOrder() {
        // liveMap contains "A" then "B"
        tracker.getOrCreate("A", System.currentTimeMillis());
        tracker.getOrCreate("B", System.currentTimeMillis());
        Collection<String> result = tracker.allComponents();
        assertEquals(List.of("A", "B"), new ArrayList<>(result), "Live components should be returned in insertion/access order");
    }

    @Test
    void allComponents_ShouldReturnLingerComponentsOnly_InInsertionOrder() {
        // Populate liveMap first, then move both to lingerersMap.
        tracker.getOrCreate("X", System.currentTimeMillis());
        tracker.getOrCreate("Y", System.currentTimeMillis());
        tracker.endOfLife("X");
        tracker.endOfLife("Y");
        Collection<String> result = tracker.allComponents();
        assertEquals(List.of("X", "Y"), new ArrayList<>(result), "Linger components should be returned in insertion/access order when liveMap is empty");
    }

    @Test
    void allComponents_ShouldConcatenateLiveThenLinger_InCorrectOrder() {
        // liveMap = ["A","B"]; lingerersMap = ["X","Y"]
        tracker.getOrCreate("A", System.currentTimeMillis());
        tracker.getOrCreate("B", System.currentTimeMillis());
        tracker.getOrCreate("X", System.currentTimeMillis());
        tracker.getOrCreate("Y", System.currentTimeMillis());
        tracker.endOfLife("X");
        tracker.endOfLife("Y");
        Collection<String> result = tracker.allComponents();
        assertEquals(List.of("A", "B", "X", "Y"), new ArrayList<>(result), "Result should contain live components first, then lingering ones, preserving each map's order");
    }

    @Test
    void allComponents_ShouldReflectAccessOrderChange_InLiveMap() {
        // liveMap initially ["A","B","C"]; access "B" -> order becomes ["A","C","B"]
        tracker.getOrCreate("A", System.currentTimeMillis());
        tracker.getOrCreate("B", System.currentTimeMillis());
        tracker.getOrCreate("C", System.currentTimeMillis());
        // Access "B" via find (which touches the entry and moves it to the end because the map is access‑ordered)
        assertEquals("B", tracker.find("B"));
        Collection<String> result = tracker.allComponents();
        assertEquals(List.of("A", "C", "B"), new ArrayList<>(result), "Accessing a component should move it to the end of the liveMap order");
    }

    @Test
    void allComponents_ShouldReturnIndependentCollection() {
        // liveMap = ["A"]; lingerersMap = ["X"]
        tracker.getOrCreate("A", System.currentTimeMillis());
        tracker.getOrCreate("X", System.currentTimeMillis());
        tracker.endOfLife("X");
        Collection<String> firstCall = tracker.allComponents();
        assertTrue(firstCall instanceof List, "Implementation returns an ArrayList");
        // Modify the returned collection
        ((List<String>) firstCall).add("DUMMY");
        // Second call must not see the modification
        Collection<String> secondCall = tracker.allComponents();
        assertEquals(List.of("A", "X"), new ArrayList<>(secondCall), "Subsequent calls must return a fresh collection reflecting only the internal state");
    }

    @Test
    void allComponents_nullEntryInLiveMap_ShouldThrowNPE() throws Exception {
        // Insert a null Entry into liveMap via reflection
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        LinkedHashMap<String, ?> liveMap = (LinkedHashMap<String, ?>) liveMapField.get(tracker);
        // deliberately corrupt the map
        liveMap.put("nullKey", null);
        assertThrows(NullPointerException.class, () -> tracker.allComponents(), "Iterating over a null Entry in liveMap must raise NullPointerException");
    }

    @Test
    void allComponents_nullEntryInLingerersMap_ShouldThrowNPE() throws Exception {
        // Populate a normal live component so that lingerersMap exists
        tracker.getOrCreate("A", System.currentTimeMillis());
        // Insert a null Entry into lingerersMap via reflection
        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        LinkedHashMap<String, ?> lingerersMap = (LinkedHashMap<String, ?>) lingerersMapField.get(tracker);
        // deliberately corrupt the map
        lingerersMap.put("nullKey", null);
        assertThrows(NullPointerException.class, () -> tracker.allComponents(), "Iterating over a null Entry in lingerersMap must raise NullPointerException");
    }

    @Test
    void allComponents_nullLiveMap_ShouldThrowNPE() throws Exception {
        // Set liveMap field to null via reflection
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, null);
        assertThrows(NullPointerException.class, () -> tracker.allComponents(), "Calling allComponents when liveMap is null must raise NullPointerException");
    }

    @Test
    void allComponents_nullLingerersMap_ShouldThrowNPE() throws Exception {
        // Set lingerersMap field to null via reflection
        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        lingerersMapField.set(tracker, null);
        assertThrows(NullPointerException.class, () -> tracker.allComponents(), "Calling allComponents when lingerersMap is null must raise NullPointerException");
    }

    // already cover the required scenarios.
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideAllComponentsScenarios")
    void allComponents_Parameterized(String description, Runnable setup, List<String> expected) {
        // prepare the internal state
        setup.run();
        Collection<String> actual = tracker.allComponents();
        assertEquals(expected, new ArrayList<>(actual), description);
    }
}