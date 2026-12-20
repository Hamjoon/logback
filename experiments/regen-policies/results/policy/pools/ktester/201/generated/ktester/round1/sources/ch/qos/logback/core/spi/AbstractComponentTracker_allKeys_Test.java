package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class AbstractComponentTracker_allKeys_Test {

    private TestComponentTracker tracker;

    /**
     * Simple holder class mirroring the package‑private {@code Entry} used by
     * {@link AbstractComponentTracker}. It is recreated here because the original
     * class is not visible outside the package. The generic type matches the
     * tracker’s component type.
     */
    private static class Entry<C> {

        final C component;

        Entry(C component) {
            this.component = component;
        }
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * used only for exercising the {@code allKeys()} method.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For the purpose of these tests the component itself is not used.
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale in these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No side‑effects required for the tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestComponentTracker();
        // Ensure the internal maps are empty before each test.
        tracker.liveMap.clear();
        tracker.lingerersMap.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid cross‑test contamination.
        tracker = null;
    }

    /**
     * Provides combinations of which internal maps are set to {@code null}
     * for the parameterized exception test.
     *
     * @return a stream of {@code boolean[]} where index 0 = liveMap null,
     *         index 1 = lingerersMap null.
     */
    private static Stream<boolean[]> nullMapProvider() {
        return Stream.of(// liveMap null, lingerersMap valid
        new boolean[] { true, false }, // liveMap valid, lingerersMap null
        new boolean[] { false, true }, // both null
        new boolean[] { true, true });
    }

    @Test
    void allKeysShouldReturnUnionOfLiveAndLingererKeys() {
        // GIVEN: populate liveMap and lingerersMap with distinct keys
        tracker.liveMap.put("live1", null);
        tracker.liveMap.put("live2", null);
        tracker.lingerersMap.put("linger1", null);
        tracker.lingerersMap.put("linger2", null);
        // WHEN: allKeys is invoked
        Set<String> result = tracker.allKeys();
        // THEN: result contains all keys from both maps
        Set<String> expected = new HashSet<>();
        expected.add("live1");
        expected.add("live2");
        expected.add("linger1");
        expected.add("linger2");
        assertEquals(expected, result, "allKeys should return the union of live and lingerer keys");
    }

    @Test
    void allKeysShouldReturnEmptySetWhenNoKeysPresent() {
        // GIVEN: both maps are empty (handled by @BeforeEach)
        // WHEN
        Set<String> result = tracker.allKeys();
        // THEN
        assertTrue(result.isEmpty(), "allKeys should be empty when there are no entries");
    }

    @Test
    void allKeysShouldReturnIndependentCopy() {
        // GIVEN
        tracker.liveMap.put("key", null);
        Set<String> firstCall = tracker.allKeys();
        // WHEN: modify underlying map after the call
        tracker.liveMap.put("newKey", null);
        Set<String> secondCall = tracker.allKeys();
        // THEN: first call should not contain the newly added key
        assertFalse(firstCall.contains("newKey"), "The set returned by allKeys must be a copy, not a live view");
        // And second call should contain both keys
        assertTrue(secondCall.containsAll(Set.of("key", "newKey")), "Subsequent calls should reflect current map contents");
    }

//     @ParameterizedTest(name = "allKeys throws NPE when liveNull={0}, lingerNull={1}")
//     @MethodSource("nullMapProvider")
//     void allKeysShouldThrowNullPointerExceptionWhenInternalMapsAreNull(boolean liveNull, boolean lingerNull) throws Exception {
//         // GIVEN: manipulate the internal maps via reflection
//         Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
//         liveMapField.setAccessible(true);
//         Field lingerMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
//         lingerMapField.setAccessible(true);
//         if (liveNull) {
//             liveMapField.set(tracker, null);
//         } else {
//             // ensure a non‑null map with at least one entry (value can be null)
//             liveMapField.set(tracker, new LinkedHashMap<String, AbstractComponentTracker.Entry<String>>());
//             @SuppressWarnings("unchecked")
//             LinkedHashMap<String, AbstractComponentTracker.Entry<String>> liveMap = (LinkedHashMap<String, AbstractComponentTracker.Entry<String>>) liveMapField.get(tracker);
//             liveMap.put("dummy", null);
//         }
//         if (lingerNull) {
//             lingerMapField.set(tracker, null);
//         } else {
//             lingerMapField.set(tracker, new LinkedHashMap<String, AbstractComponentTracker.Entry<String>>());
//             @SuppressWarnings("unchecked")
//             LinkedHashMap<String, AbstractComponentTracker.Entry<String>> lingerMap = (LinkedHashMap<String, AbstractComponentTracker.Entry<String>>) lingerMapField.get(tracker);
//             lingerMap.put("dummyL", null);
//         }
//         // WHEN / THEN: invoking allKeys must throw NullPointerException
//         assertThrows(NullPointerException.class, () -> tracker.allKeys(), "Expected NullPointerException when liveMap=" + (liveNull ? "null" : "non‑null") + " and lingerersMap=" + (lingerNull ? "null" : "non‑null"));
//     }
}