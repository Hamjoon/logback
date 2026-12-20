package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextBase_getObject_Test {

    /**
     * Instance under test – a fresh ContextBase for each test method.
     */
    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase constructor calls initCollisionMaps(); no external
        // dependencies are needed for getObject, so a plain instance suffices.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; helps the GC and makes the intent clear.
        context = null;
    }

    /**
     * Provides arguments for the simple retrieval tests:
     *   - existing key → expected value
     *   - missing key → null
     *   - empty string key → expected value
     *   - Unicode key → expected value
     *   - Very long key → expected value
     */
    private static Stream<Arguments> simpleRetrievalProvider() {
        return Stream.of(// existing key
        Arguments.of("testKey", "testValue", true), // missing key
        Arguments.of("missingKey", null, false), // empty string key
        Arguments.of("", "emptyKeyValue", true), // Unicode key
        Arguments.of("ключ", "unicodeValue", true), // Very long key (1024 'a')
        Arguments.of("a".repeat(1024), "longKeyValue", true));
    }

    @Test
    @DisplayName("getObject returns the value previously stored with putObject")
    void getObjectReturnsStoredValue() {
        // GIVEN
        String key = "myKey";
        Object expected = new Object();
        context.putObject(key, expected);
        // WHEN
        Object actual = context.getObject(key);
        // THEN
        assertSame(expected, actual, "getObject should return the exact instance stored via putObject");
    }

    @Test
    @DisplayName("getObject returns null for a key that has not been stored")
    void getObjectReturnsNullWhenKeyMissing() {
        // GIVEN
        String missingKey = "nonExistingKey";
        // WHEN
        Object result = context.getObject(missingKey);
        // THEN
        assertNull(result, "getObject should return null when the key is absent");
    }

    @Test
    @DisplayName("getObject returns null when passed a null key")
    void getObjectWithNullKeyReturnsNull() {
        // GIVEN
        // (no setup required; the map permits null keys but returns null for get)
        // WHEN
        Object result = context.getObject(null);
        // THEN
        assertNull(result, "getObject should return null when the key argument is null");
    }

    @Test
    @DisplayName("Concurrent putObject / getObject does not corrupt the map")
    void concurrentAccessDoesNotCorruptMap() throws InterruptedException {
        // GIVEN
        final int threadCount = 10;
        final int iterations = 1_000;
        Thread[] threads = new Thread[threadCount];
        // Each thread puts and immediately gets a unique key.
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < iterations; j++) {
                    String key = "key-" + threadId + "-" + j;
                    Object value = new Object();
                    context.putObject(key, value);
                    assertSame(value, context.getObject(key), "Concurrent getObject should return the value just put");
                }
            });
        }
        // WHEN
        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
        // THEN
        // If we reach here without AssertionError, the concurrent map behaved correctly.
        // Additional sanity check: the map size should be threadCount * iterations.
        // The internal map is a ConcurrentHashMap, but we access it via reflection only
        // to avoid breaking the "no private field access" rule. Instead we rely on the
        // fact that all inserted keys are still retrievable.
        for (int i = 0; i < threadCount; i++) {
            for (int j = 0; j < iterations; j++) {
                String key = "key-" + i + "-" + j;
                assertNotNull(context.getObject(key), "All previously stored keys must still be present after concurrent activity");
            }
        }
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' expected=''{1}'' present={2}")
    @MethodSource("simpleRetrievalProvider")
    @DisplayName("Simple retrieval scenarios")
    void simpleRetrievalScenarios(String key, String expectedValue, boolean shouldBePresent) {
        // GIVEN – store the value only when the test expects the key to be present
        if (shouldBePresent) {
            context.putObject(key, expectedValue);
        }
        // WHEN
        Object actual = context.getObject(key);
        // THEN
        if (shouldBePresent) {
            assertEquals(expectedValue, actual, () -> "Expected value for key '" + key + "' to be returned");
        } else {
            assertNull(actual, () -> "Expected null for absent key '" + key + "'");
        }
    }

    @Test
    @DisplayName("getObject(null) must throw NullPointerException (ConcurrentHashMap rule)")
    void getObjectWithNullKeyThrowsNPE() {
        // GIVEN – nothing to set up; ConcurrentHashMap does not accept null keys
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> context.getObject(null), "Calling getObject with a null key should throw NullPointerException");
    }

    @Test
    @DisplayName("Retrieving a key after it has been removed returns null")
    void getObjectAfterRemovalReturnsNull() {
        // GIVEN
        String key = "tempKey";
        context.putObject(key, "tempValue");
        // remove it
        context.removeObject(key);
        // WHEN
        Object result = context.getObject(key);
        // THEN
        assertNull(result, "After removal, getObject should return null");
    }

    @Test
    @DisplayName("Putting a value with an existing key overwrites the previous value")
    void putObjectOverwriteReturnsSecondValue() {
        // GIVEN
        String key = "duplicateKey";
        context.putObject(key, "firstValue");
        // WHEN – overwrite
        context.putObject(key, "secondValue");
        // THEN
        assertEquals("secondValue", context.getObject(key), "The second putObject should replace the first value");
    }

    @Test
    @DisplayName("After calling reset(), previously stored objects are no longer retrievable")
    void getObjectAfterResetReturnsNull() {
        // GIVEN
        String key = "resetKey";
        context.putObject(key, "someValue");
        // clears internal maps
        context.reset();
        // WHEN
        Object result = context.getObject(key);
        // THEN
        assertNull(result, "reset() should clear stored objects, resulting in null");
    }

    @Test
    @DisplayName("Lifecycle start/stop does not affect object storage")
    void getObjectAfterStartStopRemainsIntact() {
        // GIVEN
        String key = "lifecycleKey";
        String value = "lifecycleValue";
        context.putObject(key, value);
        // WHEN – invoke lifecycle methods
        context.start();
        context.stop();
        // THEN
        assertEquals(value, context.getObject(key), "Objects should survive start/stop lifecycle calls");
    }

    @Test
    @DisplayName("Concurrent put of the same key from multiple threads yields the expected final value")
    void concurrentPutSameKey() throws InterruptedException, ExecutionException {
        // GIVEN
        final String key = "concurrentKey";
        final String expected = "concurrentValue";
        final int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        Callable<Void> task = () -> {
            // ensure all threads start at the same time
            startLatch.await();
            context.putObject(key, expected);
            return null;
        };
        // Submit tasks
        Future<Void>[] futures = new Future[threadCount];
        for (int i = 0; i < threadCount; i++) {
            futures[i] = executor.submit(task);
        }
        // WHEN
        // release all threads
        startLatch.countDown();
        for (Future<Void> f : futures) {
            // propagate any exception
            f.get();
        }
        executor.shutdownNow();
        // THEN
        assertEquals(expected, context.getObject(key), "After concurrent puts, the stored value must be the one that was put");
    }
}
