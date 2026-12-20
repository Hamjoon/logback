package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class EncoderBase_start_Test {

    private EncoderBase<String> encoder;

    /**
     * Simple concrete subclass used only for testing the base class behaviour.
     */
    private static class DummyEncoder extends EncoderBase<String> {

        /**
         * EncoderBase (via Encoder) requires a concrete {@code encode} implementation.
         * For the purpose of these tests we simply return {@code null}.
         */
        @Override
        public byte[] encode(String event) {
            // No actual encoding performed – this is just a stub.
            return null;
        }

        // EncoderBase (via Encoder) requires concrete header/footer byte arrays.
        @Override
        public byte[] headerBytes() {
            // No header for this dummy implementation.
            return null;
        }

        @Override
        public byte[] footerBytes() {
            // No footer for this dummy implementation.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        encoder = new DummyEncoder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering references remain.
        encoder = null;
    }

    @Test
    void start_setsStartedFlagAndIsStartedReturnsTrue() {
        // given: a freshly created encoder (started flag defaults to false)
        assertFalse(encoder.isStarted(), "Encoder should not be started before calling start()");
        // when: start() is invoked
        encoder.start();
        // then: the started flag is true and isStarted() reflects it
        assertTrue(encoder.isStarted(), "Encoder should be started after calling start()");
    }

    @Test
    void start_multipleCalls_stillReturnsTrue() {
        // first call
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started after first start()");
        // second call – should have no adverse effect
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should remain started after second start()");
    }

    @Test
    void start_afterStop_resetsStartedFlagToTrue() {
        // start and then stop (stop() is defined in the super‑class hierarchy)
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started");
        // assume stop() clears the started flag
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should not be started after stop()");
        // start again
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started again after start() following stop()");
    }

    @Test
    void start_concurrentInvocations_resultIsStartedTrue() throws InterruptedException {
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // each thread will wait until all are ready, then invoke start()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal readiness
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                    // invoke the method under test
                    encoder.start();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    // signal task completion
                    doneLatch.countDown();
                }
            });
        }
        // Wait until every thread is ready, then release them simultaneously
        readyLatch.await();
        startLatch.countDown();
        // Wait for all threads to finish
        doneLatch.await();
        executor.shutdownNow();
        // The final state must be started = true
        assertTrue(encoder.isStarted(), "Encoder should be started after concurrent invocations of start()");
    }

    @Test
    void start_concurrentRepeatedInvocations_noExceptionAndStartedTrue() throws InterruptedException, ExecutionException {
        final int taskCount = 100;
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        // Submit many independent tasks that each call start()
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < taskCount; i++) {
            tasks.add(() -> {
                // Using assertDoesNotThrow to capture any unexpected RuntimeException/Error
                assertDoesNotThrow(() -> encoder.start(), "start() should never throw, even under heavy concurrent usage");
                return null;
            });
        }
        // Invoke all tasks and wait for completion
        List<Future<Void>> futures = executor.invokeAll(tasks);
        // Propagate any exception that might have escaped the Callable
        for (Future<Void> f : futures) {
            f.get();
        }
        executor.shutdownNow();
        // After all calls the encoder must be in the started state
        assertTrue(encoder.isStarted(), "Encoder should be started after many concurrent start() calls");
    }
}
