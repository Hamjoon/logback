package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link AsyncAppenderBase}.
 */
public class AsyncAppenderBase_start_3_SBTest {

    @Test
    public void testStart() {
        // Create a concrete instance of AsyncAppenderBase for String events
        TestAsyncAppender appender = new TestAsyncAppender();

        // Attach a mock appender so that appenderCount > 0
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = Mockito.mock(Appender.class);
        appender.addAppender(mockAppender);

        // Use a small, valid queue size to keep the test fast
        appender.setQueueSize(10);

        // Invoke the method under test
        appender.start();

        // ---- Assertions -------------------------------------------------------
        // The appender should be marked as started
        assertTrue("Appender should be started", appender.isStarted());

        // A blocking queue must have been created
        assertNotNull("BlockingQueue must not be null", appender.getBlockingQueue());

        // The discardingThreshold should be set to queueSize / 5 (10 / 5 = 2)
        assertEquals("Discarding threshold should be queueSize/5", 2, appender.getDiscardingThreshold());

        // The worker thread must exist and be alive
        Thread worker = appender.getWorkerThread();
        assertNotNull("Worker thread must not be null", worker);
        assertTrue("Worker thread should be alive after start()", worker.isAlive());

        // No error messages should have been recorded
        assertTrue("No error messages should have been added", appender.getErrorMessages().isEmpty());

        // Clean up the worker thread to avoid thread‑leak in the test suite
        appender.stop();
    }

    /**
     * Minimal concrete subclass exposing the protected state of {@link AsyncAppenderBase}
     * for verification in tests.
     */
    static class TestAsyncAppender extends AsyncAppenderBase<String> {

        private final java.util.List<String> errorMessages = new java.util.ArrayList<>();
        private final java.util.List<String> infoMessages = new java.util.ArrayList<>();

        @Override
        protected void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        protected void addInfo(String msg) {
            infoMessages.add(msg);
        }

        /** Returns the error messages captured via {@code addError}. */
        java.util.List<String> getErrorMessages() {
            return errorMessages;
        }

        /** Returns the info messages captured via {@code addInfo}. */
        java.util.List<String> getInfoMessages() {
            return infoMessages;
        }

        /** Exposes the internal blocking queue created by {@code start()}. */
        java.util.concurrent.BlockingQueue<String> getBlockingQueue() {
            return this.blockingQueue;
        }

        /** Exposes the worker thread created by {@code AsyncAppenderBase}. */
        Thread getWorkerThread() {
            return this.worker;
        }

        /** Exposes the computed discarding threshold. */
        int getDiscardingThreshold() {
            return this.discardingThreshold;
        }
    }
}
