package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#start()}.
 */
public class AsyncAppenderBase_start_3_SBTest {

    /**
     * Verifies the three distinct early‑exit/error paths of {@code start()}
     * and the successful start path, all in a single test method.
     */
    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. No attached appenders → error, not started
        // -----------------------------------------------------------------
        TestAsyncAppender noAppender = new TestAsyncAppender();
        noAppender.setContext(new ContextBase());
        // keep default queueSize (128) – valid
        noAppender.start();

        assertFalse("Appender should not be started when no appenders are attached", noAppender.isStarted());

        // the error message should be present in the status list
        boolean foundNoAppenderError = noAppender.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("No attached appenders found."));
        assertTrue("Expected error about missing appenders", foundNoAppenderError);

        // clean up (no worker thread was started, but stop is safe)
        noAppender.stop();

        // -----------------------------------------------------------------
        // 2. Invalid queue size → error, not started
        // -----------------------------------------------------------------
        TestAsyncAppender badQueue = new TestAsyncAppender();
        badQueue.setContext(new ContextBase());
        // attach a dummy appender so we pass the first check
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        badQueue.addAppender(mockAppender);
        // set an illegal queue size
        badQueue.setQueueSize(0);
        badQueue.start();

        assertFalse("Appender should not be started with an invalid queue size", badQueue.isStarted());

        boolean foundQueueError = badQueue.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getMessage().contains("Invalid queue size [0]"));
        assertTrue("Expected error about invalid queue size", foundQueueError);

        badQueue.stop();

        // -----------------------------------------------------------------
        // 3. Proper configuration → started, queue created, worker alive, etc.
        // -----------------------------------------------------------------
        TestAsyncAppender good = new TestAsyncAppender();
        good.setContext(new ContextBase());
        good.addAppender(mockAppender);
        good.setQueueSize(2);               // small but valid
        good.setDiscardingThreshold(AsyncAppenderBase.UNDEFINED); // ensure default logic runs
        good.start();

        // verify that the appender is marked as started
        assertTrue("Appender should be started with valid configuration", good.isStarted());

        // blockingQueue must be non‑null and have the requested capacity
        assertNotNull("blockingQueue should be created", good.blockingQueue);
        assertEquals("Queue capacity should match the configured size", 2, good.blockingQueue.remainingCapacity() + good.blockingQueue.size());

        // discardingThreshold should be set to queueSize/5 (integer division)
        assertEquals("discardingThreshold should default to queueSize/5", 2 / 5, good.discardingThreshold);

        // worker thread must be a daemon and must be alive
        assertTrue("Worker thread should be daemon", good.worker.isDaemon());
        assertTrue("Worker thread should be alive after start()", good.worker.isAlive());

        // clean up the worker thread
        good.stop();
        // give the worker a moment to terminate
        try {
            good.worker.join(1000);
        } catch (InterruptedException ignored) {
        }
        assertFalse("Worker thread should have terminated after stop()", good.worker.isAlive());
    }

    /**
     * Minimal concrete subclass of {@link AsyncAppenderBase} required for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op for test purposes
        }
    }
}
