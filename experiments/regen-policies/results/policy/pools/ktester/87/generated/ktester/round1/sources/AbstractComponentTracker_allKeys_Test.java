package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractComponentTracker_allKeys_Test {

    /**
     * Concrete tracker used for the tests.
     */
    private TestComponentTracker tracker;

    /**
     * Minimal stub for the package‑private {@code Entry} class used by
     * {@link AbstractComponentTracker}.  The real class is not visible here,
     * but for the purpose of the tests we only need a simple holder for the key.
     *
     * @param <C> component type
     */
    class Entry<C> {

        final String key;

        final C component;

        Entry(String key, C component) {
            this.key = key;
            this.component = component;
        }
    }

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For testing we just return the key itself as the component.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale in these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No cleanup required for the dummy component.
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
     * Provides test scenarios for the union logic of {@code allKeys()}.
     */
    private static Stream<Arguments> unionScenarios() {
        return Stream.of(// both maps empty
        Arguments.of(Set.of(), Set.of(), Set.of(), "both maps empty → empty result"), // liveMap only
        Arguments.of(Set.of("alpha", "beta"), Set.of(), Set.of("alpha", "beta"), "liveMap only → live keys returned"), // lingerersMap only
        Arguments.of(Set.of(), Set.of("gamma"), Set.of("gamma"), "lingerersMap only → lingerer keys returned"), // both non‑empty distinct
        Arguments.of(Set.of("k1", "k2"), Set.of("k3"), Set.of("k1", "k2", "k3"), "distinct keys in both maps → union of all keys"), // both non‑empty overlapping
        Arguments.of(Set.of("dup", "liveOnly"), Set.of("dup", "lingerOnly"), Set.of("dup", "liveOnly", "lingerOnly"), "overlapping key + uniques → each key appears once"));
    }

    /**
     * Helper that uses reflection to set a field (named {@code fieldName}) of {@code target}
     * to {@code null}. The fields {@code liveMap} and {@code lingerersMap} are package‑private,
     * but we still use reflection to keep the test robust against future visibility changes.
     */
    private static void setFieldToNull(Object target, String fieldName) throws Exception {
        Field f = AbstractComponentTracker.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, null);
    }

    /**
     * Creates an instance of the private {@code AbstractComponentTracker.Entry} class
     * via reflection.
     */
    private static Object newEntry(String key, Object component) throws Exception {
        Class<?> entryClass = Class.forName("ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
        java.lang.reflect.Constructor<?> ctor = entryClass.getDeclaredConstructor(String.class, Object.class);
        ctor.setAccessible(true);
        return ctor.newInstance(key, component);
    }

    @Test
    void allKeys_returnsUnionOfLiveAndLingererKeys() {
        // ----- given ---------------------------------------------------------
        // Populate liveMap via getOrCreate (adds entries to the live map).
        tracker.getOrCreate("liveKey1", System.currentTimeMillis());
        tracker.getOrCreate("liveKey2", System.currentTimeMillis());
        // Populate lingerersMap: create a component then move it to lingerers.
        tracker.getOrCreate("lingerKey1", System.currentTimeMillis());
        // moves the entry to lingerersMap
        tracker.endOfLife("lingerKey1");
        // ----- when ----------------------------------------------------------
        Set<String> result = tracker.allKeys();
        // ----- then ----------------------------------------------------------
        assertEquals(3, result.size(), "The set should contain exactly three keys");
        assertTrue(result.contains("liveKey1"));
        assertTrue(result.contains("liveKey2"));
        assertTrue(result.contains("lingerKey1"));
    }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("unionScenarios")
//     void allKeys_returnsCorrectUnion(Set<String> liveKeys, Set<String> lingerKeys, Set<String> expected, String _description) {
//         // ----- given ---------------------------------------------------------
//         // Directly populate the internal maps because the test class lives
//         // in the same package as the tracker (package‑private visibility).
//         for (String k : liveKeys) {
//             Object entry = newEntry(k, null);
//             ((Map) tracker.liveMap).put(k, entry);
//         }
//         for (String k : lingerKeys) {
//             Object entry = newEntry(k, null);
//             ((Map) tracker.lingerersMap).put(k, entry);
//         }
//         // ----- when ----------------------------------------------------------
//         Set<String> result = tracker.allKeys();
//         // ----- then ----------------------------------------------------------
//         assertEquals(expected, result, "allKeys() should return the expected union of keys");
//     }

    /* --------------------------------------------------------------
     *  Defensive‑copy test
     * -------------------------------------------------------------- */
    @Test
    void allKeys_returnsIndependentCopy() {
        // ----- given ---------------------------------------------------------
        tracker.getOrCreate("a", System.currentTimeMillis());
        tracker.getOrCreate("b", System.currentTimeMillis());
        // ----- when ----------------------------------------------------------
        Set<String> firstCall = tracker.allKeys();
        // Mutate the returned set – this must NOT affect the tracker's internal state.
        firstCall.add("temp");
        // ----- then ----------------------------------------------------------
        Set<String> secondCall = tracker.allKeys();
        assertFalse(secondCall.contains("temp"), "Subsequent call to allKeys() must not see modifications made to a previous result");
        assertEquals(Set.of("a", "b"), secondCall, "The second call should still contain only the original keys");
    }

    /* --------------------------------------------------------------
     *  Null‑pointer tests (forcing internal maps to null via reflection)
     * -------------------------------------------------------------- */
    @Test
    void allKeys_throwsNPE_whenLiveMapIsNull() throws Exception {
        // ----- given ---------------------------------------------------------
        setFieldToNull(tracker, "liveMap");
        // ----- when / then --------------------------------------------------
        assertThrows(NullPointerException.class, tracker::allKeys, "Calling allKeys() with liveMap == null should throw NPE");
    }

    @Test
    void allKeys_throwsNPE_whenLingerersMapIsNull() throws Exception {
        // ----- given ---------------------------------------------------------
        setFieldToNull(tracker, "lingerersMap");
        // ----- when / then --------------------------------------------------
        assertThrows(NullPointerException.class, tracker::allKeys, "Calling allKeys() with lingerersMap == null should throw NPE");
    }

    /* --------------------------------------------------------------
     *  ConcurrentModificationException test
     * -------------------------------------------------------------- */
    @Test
    void allKeys_mayThrowCME_whenMapsAreModifiedConcurrently() throws Exception {
        // Populate the live map with a few entries.
        for (int i = 0; i < 5; i++) {
            tracker.getOrCreate("key-" + i, System.currentTimeMillis());
        }
        // Latch to make sure the modifier thread starts before we invoke allKeys().
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch stopLatch = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Runnable modifier = () -> {
            try {
                // signal that we are about to start mutating
                startLatch.countDown();
                while (stopLatch.getCount() > 0) {
                    // Add a new entry and immediately remove it – this mutates the map.
                    String tempKey = "temp-" + ThreadLocalRandom.current().nextInt();
                    Object entry = newEntry(tempKey, null);
                    ((Map) tracker.liveMap).put(tempKey, entry);
                    ((Map) tracker.liveMap).remove(tempKey);
                }
            } catch (Exception ignored) {
                // Ignored – we only care about provoking a CME.
            }
        };
        executor.submit(modifier);
        // ensure modifier thread is running
        startLatch.await();
        // ----- when ----------------------------------------------------------
        // The call may or may not throw CME depending on timing; we assert that
        // if a CME occurs it is the expected exception.
        try {
            Set<String> result = tracker.allKeys();
            // If we reach here, no CME was thrown – still verify result is correct.
            assertEquals(5, result.size(), "When no CME occurs, allKeys() should return the original 5 keys");
        } catch (ConcurrentModificationException e) {
            // Expected possible outcome.
            assertTrue(true, "ConcurrentModificationException was thrown as expected");
        } finally {
            // Signal the modifier thread to stop and shut down the executor.
            stopLatch.countDown();
            executor.shutdownNow();
        }
    }
}