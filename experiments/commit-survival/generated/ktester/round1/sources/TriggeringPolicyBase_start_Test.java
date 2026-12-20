package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TriggeringPolicyBase_start_Test {

    private TestTriggeringPolicy policy;

    /**
     * Simple concrete implementation used only for testing the base behaviour.
     */
    private static class TestTriggeringPolicy extends TriggeringPolicyBase<Object> {

        // No additional behaviour required for the start() tests.
        /**
         * Stub implementation – the tests in this class are only interested in the
         * lifecycle methods defined in {@link TriggeringPolicyBase}.  Returning {@code false}
         * is sufficient for the contract of {@link TriggeringPolicyBase}.
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        policy = new TestTriggeringPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test; this also clears the started flag.
        if (policy != null && policy.isStarted()) {
            policy.stop();
        }
    }

    @Test
    void startShouldSetStartedFlagToTrue() {
        // Given: a freshly created policy (not started)
        assertFalse(policy.isStarted(), "Policy should be not started before invoking start()");
        // When: start() is called
        policy.start();
        // Then: the started flag must be true
        assertTrue(policy.isStarted(), "Policy should be started after invoking start()");
    }

    @Test
    void startCanBeCalledMultipleTimesWithoutChangingResult() {
        // Given: policy not started
        assertFalse(policy.isStarted());
        // When: start() is called twice
        policy.start();
        policy.start();
        // Then: the policy remains started
        assertTrue(policy.isStarted(), "Policy should stay started after multiple start() calls");
    }

    @Test
    void startAfterStopShouldSetStartedFlagToTrue() {
        // Given: policy started and then stopped
        policy.start();
        assertTrue(policy.isStarted(), "Policy must be started before stop()");
        policy.stop();
        assertFalse(policy.isStarted(), "Policy must be stopped after stop()");
        // When: start() is called again
        policy.start();
        // Then: the policy reports started = true
        assertTrue(policy.isStarted(), "Policy should be started after stop() followed by start()");
    }

    @Test
    void startIsIdempotentWhenInterleavedWithStop() {
        // Repeat the start/stop sequence several times
        for (int i = 0; i < 5; i++) {
            policy.start();
            assertTrue(policy.isStarted(), "Iteration " + i + ": policy should be started after start()");
            policy.stop();
            assertFalse(policy.isStarted(), "Iteration " + i + ": policy should be stopped after stop()");
        }
        // Final start to ensure it can be started again
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after the final start()");
    }

    @Test
    void startDoesNotThrowWhenSubclassDoesNotOverrideIt() {
        // The concrete subclass does not override start(); we simply invoke it.
        Executable invokeStart = policy::start;
        assertDoesNotThrow(invokeStart, "Calling start() on a subclass that does not override it must not throw");
    }

    @Test
    void concurrentStartInvocationsResultInStartedTrue() throws InterruptedException, ExecutionException {
        // Number of concurrent threads invoking start()
        final int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        // Each task waits until all threads are ready, then calls start()
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                // signal readiness
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // invoke start()
                policy.start();
                return null;
            }));
        }
        // Wait until every thread is ready, then release them simultaneously
        readyLatch.await();
        startLatch.countDown();
        // Ensure all tasks have completed without exception
        for (Future<?> f : futures) {
            // will re‑throw any exception from the task
            f.get();
        }
        executor.shutdownNow();
        assertTrue(policy.isStarted(), "After concurrent start() calls the policy must report started = true");
    }
}
