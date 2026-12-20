package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@ExtendWith(MockitoExtension.class)
class AppenderBase_stop_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link AppenderBase}.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for stop() tests
        }

        /**
         * Helper to force the {@code started} flag to {@code true}.
         */
        void forceStart() {
            this.started = true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        appender = null;
    }

    @Test
    @DisplayName("stop() clears the started flag when it was true")
    void stopClearsStartedFlag() {
        // given: the appender is in a started state
        appender.forceStart();
        assertTrue(appender.isStarted(), "Precondition: appender should be started");
        // when: stop() is invoked
        appender.stop();
        // then: the started flag must be false
        assertFalse(appender.isStarted(), "Appender should not be started after stop()");
    }

    @Test
    @DisplayName("stop() leaves the started flag false when it was already false")
    void stopWhenAlreadyStopped() {
        // given: the appender is not started
        assertFalse(appender.isStarted(), "Precondition: appender should not be started");
        // when: stop() is invoked
        appender.stop();
        // then: the flag remains false
        assertFalse(appender.isStarted(), "Appender should remain not started after stop()");
    }

    @Test
    @DisplayName("stop() can be called multiple times safely")
    void stopIdempotent() {
        // given: the appender is started
        appender.forceStart();
        assertTrue(appender.isStarted());
        // when: stop() is called twice
        appender.stop();
        // second call should have no adverse effect
        appender.stop();
        // then: the appender remains not started
        assertFalse(appender.isStarted());
    }

    @Test
    @DisplayName("stop_when_started – start() then stop() results in not started")
    void stopWhenStarted_usingPublicStart() {
        // given: start() is called (public API)
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender should be started after start()");
        // when: stop() is invoked
        appender.stop();
        // then: the flag must be false
        assertFalse(appender.isStarted(), "Appender should not be started after stop()");
    }

    @Test
    @DisplayName("stop_when_not_started – stop() on a never‑started appender")
    void stopWhenNotStarted_neverStarted() {
        // given: appender has never been started
        assertFalse(appender.isStarted());
        // when: stop() is invoked
        appender.stop();
        // then: still not started, no exception
        assertFalse(appender.isStarted());
    }

    @ParameterizedTest(name = "multiple_stop_calls with {0} repetitions")
    @ValueSource(ints = { 1, 2, 3, 5 })
    @DisplayName("multiple_stop_calls – repeated stop() calls keep flag false")
    void multipleStopCalls(int repetitions) {
        // given: appender is started
        appender.forceStart();
        assertTrue(appender.isStarted());
        // when: stop() is called repeatedly
        for (int i = 0; i < repetitions; i++) {
            appender.stop();
        }
        // then: flag stays false
        assertFalse(appender.isStarted(), "After " + repetitions + " stop() calls the appender must be not started");
    }

    @Test
    @DisplayName("stop_resets_started_flag_after_restart – start → stop → start")
    void stopResetsFlagAfterRestart() {
        // start the appender (public API)
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started after first start()");
        // stop it
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped after stop()");
        // start again
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started again after second start()");
    }

    @Test
    @DisplayName("stop_thread_safety – concurrent stop() calls leave flag false")
    void stopThreadSafety() throws Exception {
        // given: a started appender
        appender.forceStart();
        assertTrue(appender.isStarted());
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        // each thread will wait on startSignal then invoke stop()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal that this thread is ready
                ready.countDown();
                try {
                    // wait for the go‑signal
                    startSignal.await();
                    // invoke stop()
                    appender.stop();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    // signal completion
                    done.countDown();
                }
            });
        }
        // wait until all threads are ready
        ready.await();
        // release them simultaneously
        startSignal.countDown();
        // wait for all to finish
        done.await();
        executor.shutdownNow();
        // then: the flag must be false (volatile write from any thread is visible)
        assertFalse(appender.isStarted(), "After concurrent stop() invocations the appender must be not started");
    }
}
