package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_stop_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation SMTPAppenderBase_stop_Testthe abstract class under test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /**
         * Helper to force the appender into a started state.
         */
        void forceStart() {
            // `started` is a protected field in AppenderBase, accessible here.
            this.started = true;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for the test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void stopSetsStartedFlagToFalse() {
        // Arrange: put the appender into a started state.
        appender.forceStart();
        assertTrue(appender.isStarted(), "Precondition: appender should be started");
        // Act: invoke the method under test.
        appender.stop();
        // Assert: the started flag must now be false.
        assertFalse(appender.isStarted(), "Appender should not be started after stop()");
    }

    /**
     * Idempotence: calling stop() when already stopped must leave the flag false.
     */
    @Test
    void stopIsIdempotentWhenAlreadyStopped() {
        // Ensure the appender is initially stopped.
        assertFalse(appender.isStarted(), "Precondition: appender should start stopped");
        // First call – should keep the flag false and not throw.
        appender.stop();
        assertFalse(appender.isStarted(), "After first stop() the flag must remain false");
        // Second call – still false and no exception.
        appender.stop();
        assertFalse(appender.isStarted(), "After second stop() the flag must still be false");
    }

    /**
     * Concurrency: multiple threads invoking stop() must not throw and must end with false.
     */
    @Test
    void stopIsThreadSafeWhenInvokedConcurrently() throws Exception {
        // Arrange: start the appender once.
        appender.forceStart();
        assertTrue(appender.isStarted(), "Precondition: appender should be started");
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        // Each thread will wait on startSignal, then call stop().
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal that this thread is ready
                ready.countDown();
                try {
                    // wait for the go‑signal
                    startSignal.await();
                    // invoke the method under test
                    appender.stop();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    // signal completion
                    done.countDown();
                }
            });
        }
        // Wait until all threads are ready, then release them simultaneously.
        ready.await();
        startSignal.countDown();
        // Wait for all threads to finish (with a timeout to avoid deadlock).
        assertTrue(done.await(5, TimeUnit.SECONDS), "All stop() calls should complete in time");
        // Shut down the executor.
        executor.shutdownNow();
        // Assert: the flag must be false and no exception should have escaped.
        assertFalse(appender.isStarted(), "After concurrent stop() calls the flag must be false");
    }

    /**
     * Sequence test: start → stop → start → stop should leave the flag false at the end.
     */
    @Test
    void stopWorksAfterStartStopStartSequence() {
        // First start‑stop cycle
        appender.forceStart();
        assertTrue(appender.isStarted(), "After first forceStart() the flag must be true");
        appender.stop();
        assertFalse(appender.isStarted(), "After first stop() the flag must be false");
        // Second start‑stop cycle
        appender.forceStart();
        assertTrue(appender.isStarted(), "After second forceStart() the flag must be true");
        appender.stop();
        assertFalse(appender.isStarted(), "After second stop() the flag must be false");
    }
}