package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

class AbstractComponentTracker_getTimeout_Test {

    private TestComponentTracker tracker;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // For the purpose of the test the component can simply be the key itself.
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale in these tests.
            return false;
        }

        @Override
        protected void processPriorToRemoval(String component) {
            // No special processing required for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh tracker instance before each test.
        tracker = new TestComponentTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        tracker = null;
    }

    private static Stream<Arguments> singleTimeoutProvider() {
        return Stream.of(// positive
        Arguments.of(5_000L), // zero
        Arguments.of(0L), // negative
        Arguments.of(-1_000L), // max long
        Arguments.of(Long.MAX_VALUE), // min long
        Arguments.of(Long.MIN_VALUE));
    }

    @Test
    void getTimeoutReturnsDefaultInitially() {
        // GIVEN – a freshly created tracker (no explicit timeout set)
        // WHEN
        long timeout = tracker.getTimeout();
        // THEN
        // The default timeout should be a non‑negative value.
        // We cannot reference the constant directly because it is package‑private,
        // but the contract guarantees a sensible default.
        assertTrue(timeout >= 0, "Default timeout should be non‑negative");
    }

    @Test
    void getTimeoutReturnsValueSetViaSetter() {
        // GIVEN
        long expectedTimeout = 12_345L;
        tracker.setTimeout(expectedTimeout);
        // WHEN
        long actualTimeout = tracker.getTimeout();
        // THEN
        assertEquals(expectedTimeout, actualTimeout, "getTimeout() should return the value previously set via setTimeout()");
    }

    @Test
    void defaultTimeoutMatchesInternalField() throws Exception {
        // GIVEN a brand‑new tracker
        Field timeoutField = AbstractComponentTracker.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        long fieldValue = (Long) timeoutField.get(tracker);
        // WHEN
        long getterValue = tracker.getTimeout();
        // THEN
        assertEquals(fieldValue, getterValue, "The getter should return the same value stored in the internal timeout field");
    }

    @ParameterizedTest(name = "[{index}] setTimeout({0}) → getTimeout() = {0}")
    @MethodSource("singleTimeoutProvider")
    void getTimeoutReflectsSingleSetValue(long setValue) {
        // GIVEN
        tracker.setTimeout(setValue);
        // WHEN
        long actual = tracker.getTimeout();
        // THEN
        assertEquals(setValue, actual, "After setTimeout(" + setValue + "), getTimeout() must return the same value");
    }

    @Test
    void lastSetTimeoutWinsWhenCalledMultipleTimes() {
        // GIVEN
        tracker.setTimeout(2_000L);
        // second call should overwrite the first
        tracker.setTimeout(8_000L);
        // WHEN
        long actual = tracker.getTimeout();
        // THEN
        assertEquals(8_000L, actual, "The most recent setTimeout value should be returned");
    }

    @Test
    void repeatedSameTimeoutValueDoesNotChangeResult() {
        // GIVEN
        final long repeatedValue = 3_000L;
        final int repeatCount = 5;
        for (int i = 0; i < repeatCount; i++) {
            tracker.setTimeout(repeatedValue);
        }
        // WHEN
        long actual = tracker.getTimeout();
        // THEN
        assertEquals(repeatedValue, actual, "Repeatedly setting the same timeout should leave the value unchanged");
    }

    @Test
    void timeoutRemainsConstantAfterVariousMutations() {
        // GIVEN
        long expected = 4_500L;
        tracker.setTimeout(expected);
        // Perform a variety of operations that mutate internal maps / fields
        tracker.setMaxComponents(10);
        tracker.getOrCreate("key1", System.currentTimeMillis());
        tracker.find("key1");
        tracker.removeStaleComponents(System.currentTimeMillis());
        // WHEN
        long actual = tracker.getTimeout();
        // THEN
        assertEquals(expected, actual, "Timeout must stay unchanged after other tracker operations");
    }

    @Test
    void concurrentSetAndGetTimeoutOperationsYieldAValidValue() throws Exception {
        // GIVEN
        final List<Long> timeoutValues = List.of(1_000L, 2_000L, 3_000L, 4_000L, 5_000L, 6_000L, 7_000L, 8_000L, 9_000L, 10_000L);
        // 10 setter threads
        final int threadCount = timeoutValues.size();
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount + 5);
        final CountDownLatch readyLatch = new CountDownLatch(threadCount);
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // Submit setter threads
        for (Long v : timeoutValues) {
            executor.submit(() -> {
                // signal readiness
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                    tracker.setTimeout(v);
                } catch (InterruptedException ignored) {
                } finally {
                    // signal completion
                    doneLatch.countDown();
                }
            });
        }
        // Ensure all setter threads are ready before starting the race
        readyLatch.await();
        // Fire them all at once
        startLatch.countDown();
        // Wait for all setters to finish
        doneLatch.await();
        // Additionally, spawn a few reader threads that just call getTimeout()
        // (they are not strictly required for the assertion but increase concurrency)
        List<Future<Long>> readFutures = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            readFutures.add(executor.submit(() -> tracker.getTimeout()));
        }
        // Wait for readers (ignore their results)
        for (Future<Long> f : readFutures) {
            // just to ensure they have run
            f.get();
        }
        executor.shutdownNow();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        // WHEN
        long finalTimeout = tracker.getTimeout();
        // THEN
        assertTrue(timeoutValues.contains(finalTimeout), "Final timeout should be one of the values that were set concurrently");
    }
}
