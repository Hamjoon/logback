package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class AppenderBase_start_Test {

    /**
     * Concrete implementation used for testing.
     */
    private AppenderBase<String> appender;

    /**
     * Simple concrete subclass of {@link AppenderBase}.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we only need a concrete class to instantiate AppenderBase.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender if it was started, ensuring clean state.
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void start_ShouldSetStartedFlagToTrue() {
        // Given: a newly created appender (started == false by default)
        assertFalse(appender.isStarted(), "Appender should not be started before invoking start()");
        // When: start() is called
        appender.start();
        // Then: the started flag must be true
        assertTrue(appender.isStarted(), "Appender should be started after invoking start()");
    }

    @Test
    void start_CanBeCalledMultipleTimes_IdempotentBehavior() {
        // Given: appender not started
        assertFalse(appender.isStarted());
        // When: start() is called twice
        appender.start();
        appender.start();
        // Then: still started (no exception, flag remains true)
        assertTrue(appender.isStarted(), "Appender should remain started after multiple start() calls");
    }

    @Test
    void start_ConcurrentInvocation_ShouldResultInStartedTrue() throws InterruptedException {
        // This test verifies that invoking start() from many threads simultaneously
        // does not lead to race conditions and leaves the appender in the started state.
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // Submit tasks that wait on startLatch before calling start()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal that this thread is ready
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                    // invoke the method under test
                    appender.start();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    // signal completion
                    doneLatch.countDown();
                }
            });
        }
        // Ensure all threads are ready before releasing them
        assertTrue(readyLatch.await(2, TimeUnit.SECONDS), "All worker threads should be ready before starting the test");
        // Release all threads at once
        startLatch.countDown();
        // Wait for all threads to finish (timeout to avoid deadlock in CI)
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All start() invocations should complete within the timeout");
        // Verify the final state of the appender
        assertTrue(appender.isStarted(), "Appender must be started after concurrent start() invocations");
        // Clean up the executor
        executor.shutdownNow();
    }
}
