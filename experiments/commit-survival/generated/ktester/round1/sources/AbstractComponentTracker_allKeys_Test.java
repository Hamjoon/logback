package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_allKeys_Test {

    private StringComponentTracker tracker;

    /**
     * Helper class mimicking the package‑private {@code Entry} used by
     * {@link AbstractComponentTracker}. The original class is not visible here,
     * so we recreate a minimal version sufficient for the tests.
     */
    private static class Entry<T> {

        final String key;

        final T component;

        Entry(String key, T component) {
            this.key = key;
            this.component = component;
        }
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * that works with {@link String} components. The abstract methods are
     * implemented trivially because the {@code allKeys()} method does not
     * depend on their behaviour.
     */
    private static class StringComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // simple identity component
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // never stale for the purpose of these tests
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // no‑op
        }

        @Override
        public Collection<String> allComponents() {
            // not needed for the current tests
            return Collections.emptyList();
        }
    }

    /**
     * Helper class mimicking the scenarios where a map contains {@code null}
     * keys.
     */
    private static class NullKeyScenario {

        final Set<String> liveKeys;

        final Set<String> lingerKeys;

        final Set<String> expected;

        final String description;

        NullKeyScenario(Set<String> liveKeys, Set<String> lingerKeys, Set<String> expected, String description) {
            this.liveKeys = liveKeys;
            this.lingerKeys = lingerKeys;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new StringComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear maps to avoid cross‑test contamination.
        tracker.liveMap.clear();
        tracker.lingerersMap.clear();
    }

    private static Stream<NullKeyScenario> nullKeyScenarios() {
        return Stream.of(new NullKeyScenario(// liveMap contains null
        Set.of((String) null), Set.of(), Set.of((String) null), "liveMap contains a single null key, lingerersMap empty"), new NullKeyScenario(Set.of(), // lingerersMap contains null
        Set.of((String) null), Set.of((String) null), "lingerersMap contains a single null key, liveMap empty"), new NullKeyScenario(Set.of((String) null, "shared"), Set.of((String) null, "shared"), Set.of((String) null, "shared"), "both maps contain null and a common non‑null key"));
    }

    /**
     * Helper that runs {@code allKeys()} while another thread mutates the supplied map.
     *
     * @param mapToMutate the map that will be changed concurrently
     * @return the exception thrown by {@code allKeys()}, or {@code null} if none.
     */
    private Throwable invokeAllKeysWithConcurrentModification(LinkedHashMap<String, Entry<String>> mapToMutate) throws InterruptedException {
        // Fill the map with many entries (null values are sufficient for the test)
        for (int i = 0; i < 10_000; i++) {
            mapToMutate.put("k" + i, null);
        }
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        // Thread that will modify the map shortly after iteration begins.
        executor.submit(() -> {
            try {
                // wait until main thread starts iteration
                startLatch.await();
                // Small pause to increase likelihood of overlap
                Thread.sleep(1);
                mapToMutate.put("concurrent", null);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        });
        // Main thread: call allKeys()
        Throwable thrown = null;
        try {
            // Signal the worker that we are about to start iteration
            startLatch.countDown();
            // this will iterate over both liveMap and lingerersMap
            tracker.allKeys();
        } catch (Throwable t) {
            thrown = t;
        } finally {
            // Ensure the worker finishes
            doneLatch.await();
            executor.shutdownNow();
        }
        return thrown;
    }

    @Test
    void allKeysWhenBothMapsAreEmptyReturnsEmptySet() {
        Set<String> result = tracker.allKeys();
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Resulting set should be empty when no keys are present");
    }

    @Test
    void allKeysIncludesOnlyLiveMapKeysWhenLingerersMapIsEmpty() {
        tracker.liveMap.put("live1", null);
        tracker.liveMap.put("live2", null);
        Set<String> result = tracker.allKeys();
        assertEquals(Set.of("live1", "live2"), result);
    }

    @Test
    void allKeysIncludesOnlyLingerersMapKeysWhenLiveMapIsEmpty() {
        tracker.lingerersMap.put("linger1", null);
        tracker.lingerersMap.put("linger2", null);
        Set<String> result = tracker.allKeys();
        assertEquals(Set.of("linger1", "linger2"), result);
    }

    @Test
    void allKeysReturnsUnionOfBothMapsWithoutDuplicates() {
        tracker.liveMap.put("common", null);
        tracker.liveMap.put("liveOnly", null);
        tracker.lingerersMap.put("common", null);
        tracker.lingerersMap.put("lingerOnly", null);
        Set<String> result = tracker.allKeys();
        assertEquals(Set.of("common", "liveOnly", "lingerOnly"), result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullKeyScenarios")
    void allKeysHandlesNullKeys(NullKeyScenario scenario) {
        for (String key : scenario.liveKeys) {
            tracker.liveMap.put(key, null);
        }
        for (String key : scenario.lingerKeys) {
            tracker.lingerersMap.put(key, null);
        }
        Set<String> result = tracker.allKeys();
        assertEquals(scenario.expected, result, "Returned set does not match expected for scenario: " + scenario.description);
    }

    @Test
    void allKeysReturnsSnapshotThatIsNotAffectedByLaterMapChanges() {
        tracker.liveMap.put("alpha", null);
        tracker.liveMap.put("beta", null);
        Set<String> snapshot = tracker.allKeys();
        tracker.liveMap.put("gamma", null);
        assertEquals(Set.of("alpha", "beta"), snapshot, "Snapshot should not reflect modifications made after allKeys() call");
    }

    @Test
    void returnedSetIsIndependentFromInternalStateWhenModifiedExternally() {
        tracker.liveMap.put("one", null);
        tracker.liveMap.put("two", null);
        tracker.lingerersMap.put("three", null);
        Set<String> result = tracker.allKeys();
        boolean removed = result.remove("two");
        assertTrue(removed, "Element should be removable from the returned copy");
        assertTrue(tracker.liveMap.containsKey("two"), "Internal liveMap must still contain the key after the returned Set is mutated");
    }

//     @Test
//     void allKeysDetectsConcurrentModificationInLiveMap() throws InterruptedException {
//         tracker.liveMap = new LinkedHashMap<>(32, 0.75f, true);
//         tracker.lingerersMap = new LinkedHashMap<>(16, 0.75f, true);
//         Throwable thrown = invokeAllKeysWithConcurrentModification(tracker.liveMap);
//         assertTrue(thrown instanceof ConcurrentModificationException, "Expected ConcurrentModificationException when liveMap is modified concurrently");
//     }

//     @Test
//     void allKeysDetectsConcurrentModificationInLingerersMap() throws InterruptedException {
//         tracker.liveMap = new LinkedHashMap<>(32, 0.75f, true);
//         tracker.lingerersMap = new LinkedHashMap<>(16, 0.75f, true);
//         Throwable thrown = invokeAllKeysWithConcurrentModification(tracker.lingerersMap);
//         assertTrue(thrown instanceof ConcurrentModificationException, "Expected ConcurrentModificationException when lingerersMap is modified concurrently");
//     }
}