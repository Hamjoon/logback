package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

class ContextBase_removeObject_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh ContextBase for each test guarantees isolation.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        context = null;
    }

    @Test
    void removeExistingObject_shouldBeAbsentAfterRemoval() {
        // given
        String key = "myKey";
        String value = "myValue";
        context.putObject(key, value);
        assertEquals(value, context.getObject(key), "pre‑condition: object must be present");
        // when
        context.removeObject(key);
        // then
        assertNull(context.getObject(key), "object should be removed");
    }

    @Test
    void removeNonExistingObject_shouldDoNothingAndNotThrow() {
        // given
        String existingKey = "present";
        String existingValue = "value";
        String missingKey = "absent";
        context.putObject(existingKey, existingValue);
        assertEquals(existingValue, context.getObject(existingKey));
        // when / then – no exception expected
        assertDoesNotThrow(() -> context.removeObject(missingKey));
        // then – existing entry must still be intact
        assertEquals(existingValue, context.getObject(existingKey), "removing a non‑existent key must not affect other entries");
    }

    @Test
    void removeOneOfMultipleObjects_onlyTargetIsRemoved() {
        // given
        String key1 = "first";
        String key2 = "second";
        String val1 = "v1";
        String val2 = "v2";
        context.putObject(key1, val1);
        context.putObject(key2, val2);
        assertEquals(val1, context.getObject(key1));
        assertEquals(val2, context.getObject(key2));
        // when
        context.removeObject(key1);
        // then
        assertNull(context.getObject(key1), "first key should be removed");
        assertEquals(val2, context.getObject(key2), "second key must remain unchanged");
    }

    @Test
    void removeExistingObject_verifiesRemoval() {
        // group: Remove existing object
        String key = "testKey";
        String value = "someValue";
        context.putObject(key, value);
        assertNotNull(context.getObject(key));
        context.removeObject(key);
        assertNull(context.getObject(key), "objectMap no longer contains the key after removal");
    }

    @Test
    void removeNonExistingKey_verifiesNoEffect() {
        // group: Remove non‑existing key
        String missingKey = "missingKey";
        // No putObject call – map stays empty
        assertDoesNotThrow(() -> context.removeObject(missingKey));
        assertNull(context.getObject(missingKey), "getObject on missing key should return null");
    }

    @Test
    void removeWithNullKey_throwsNullPointerException() {
        // group: Remove with null key
        assertThrows(NullPointerException.class, () -> context.removeObject(null), "ConcurrentHashMap does not permit null keys");
    }

    @Test
    void removeAfterOverwritingExistingKey() {
        // group: Remove after overwriting existing key
        String key = "dupKey";
        String firstValue = "first";
        String secondValue = "second";
        context.putObject(key, firstValue);
        // overwrites
        context.putObject(key, secondValue);
        assertEquals(secondValue, context.getObject(key), "latest value should be stored");
        context.removeObject(key);
        assertNull(context.getObject(key), "key should be absent after removal");
    }

    @Test
    void concurrentRemoval_singleCompetingThread() throws Exception {
        // group: Concurrent removal
        String key = "concurrentKey";
        String value = "value";
        context.putObject(key, value);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                // wait until main thread is ready
                startLatch.await();
                context.removeObject(key);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        });
        // Trigger the other thread
        startLatch.countDown();
        // Main thread also removes the key
        context.removeObject(key);
        // Wait for the other thread to finish
        doneLatch.await(2, TimeUnit.SECONDS);
        executor.shutdownNow();
        assertNull(context.getObject(key), "objectMap should no longer contain the key");
    }

    @Test
    void idempotentRemoval_multipleCalls() {
        // group: Idempotent removal
        String key = "idempotentKey";
        String value = "val";
        context.putObject(key, value);
        assertNotNull(context.getObject(key));
        // first removal
        context.removeObject(key);
        assertNull(context.getObject(key));
        // second removal – should be a no‑op and not throw
        assertDoesNotThrow(() -> context.removeObject(key));
        assertNull(context.getObject(key), "key must remain absent after second removal");
    }

    @Test
    void removalDoesNotAffectOtherKeys() {
        // group: Removal does not affect other keys
        String keyToRemove = "keyToRemove";
        String keyA = "keyA";
        String keyB = "keyB";
        String valRemove = "valRemove";
        String valA = "valA";
        String valB = "valB";
        context.putObject(keyToRemove, valRemove);
        context.putObject(keyA, valA);
        context.putObject(keyB, valB);
        context.removeObject(keyToRemove);
        assertNull(context.getObject(keyToRemove), "target key should be removed");
        assertEquals(valA, context.getObject(keyA), "other keys must stay unchanged");
        assertEquals(valB, context.getObject(keyB), "other keys must stay unchanged");
    }

    @Test
    void removeAfterContextReset() {
        // group: Remove after context reset
        String key = "resetKey";
        String value = "value";
        context.putObject(key, value);
        assertNotNull(context.getObject(key));
        // clears objectMap
        context.reset();
        assertNull(context.getObject(key), "reset should clear the map");
        // removal after reset should be a no‑op and not throw
        assertDoesNotThrow(() -> context.removeObject(key));
        assertNull(context.getObject(key), "map stays empty after removal post‑reset");
    }

    @Test
    void removeWithEmptyStringKey() {
        // group: Remove with empty string key
        String key = "";
        String value = "emptyKeyValue";
        context.putObject(key, value);
        assertEquals(value, context.getObject(key));
        context.removeObject(key);
        assertNull(context.getObject(key), "empty string key should be removed");
    }

    @Test
    void removeWithWhitespaceKey() {
        // group: Remove with whitespace key
        String key = "   ";
        String value = "whitespaceValue";
        context.putObject(key, value);
        assertEquals(value, context.getObject(key));
        context.removeObject(key);
        assertNull(context.getObject(key), "whitespace key should be removed");
    }

    @Test
    void removeWithVeryLongKey() {
        // group: Remove with very long key
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1024; i++) {
            sb.append('a');
        }
        String longKey = sb.toString();
        String value = "longKeyValue";
        context.putObject(longKey, value);
        assertEquals(value, context.getObject(longKey));
        context.removeObject(longKey);
        assertNull(context.getObject(longKey), "long key should be removed without performance issues");
    }

    @Test
    void concurrentRemovalFromMultipleThreads() throws Exception {
        // group: Concurrent removal from multiple threads
        String key = "concurrentMultiKey";
        String value = "value";
        context.putObject(key, value);
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    startLatch.await();
                    context.removeObject(key);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }));
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish quickly");
        executor.shutdownNow();
        // Verify no exceptions were thrown
        for (Future<?> f : futures) {
            // Explicitly use a lambda to avoid the ambiguous overload
            assertDoesNotThrow(() -> f.get(), "Thread should not throw an exception");
        }
        assertNull(context.getObject(key), "key must be absent after concurrent removals");
    }

    @Test
    void removeAfterPutObjectFromAnotherThread() throws Exception {
        // group: Remove after putObject with same key from another thread
        String key = "crossThreadKey";
        String value = "crossThreadValue";
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch putLatch = new CountDownLatch(1);
        CountDownLatch removeLatch = new CountDownLatch(1);
        // Thread A: puts the object
        Future<?> putFuture = executor.submit(() -> {
            context.putObject(key, value);
            // signal that put is done
            putLatch.countDown();
        });
        // Wait for the put to complete
        assertTrue(putLatch.await(2, TimeUnit.SECONDS), "Put thread should complete");
        // Thread B: removes the object
        Future<?> removeFuture = executor.submit(() -> {
            context.removeObject(key);
            removeLatch.countDown();
        });
        // Wait for removal
        assertTrue(removeLatch.await(2, TimeUnit.SECONDS), "Remove thread should complete");
        // Ensure no exceptions (use lambdas to avoid overload ambiguity)
        assertDoesNotThrow(() -> putFuture.get());
        assertDoesNotThrow(() -> removeFuture.get());
        executor.shutdownNow();
        assertNull(context.getObject(key), "object should be removed regardless of thread that performed the put");
    }
}
