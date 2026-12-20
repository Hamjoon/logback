package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_16_STest {

    /**
     * Concrete {@link AsyncAppenderBase} implementation that does not actually
     * process queued events.  The {@code subAppend} method is a no‑op, and the
     * internal worker thread is stopped immediately after the appender is
     * started so that the queue is never drained during the test.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {

        @Override
        protected void subAppend(String eventObject) {
            // No‑op – we only care about the queue state.
        }
    }

    @Test
    public void testGetRemainingCapacity() throws Exception {
        // Create an appender with a small, known queue size.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(4);
        appender.start();

        // -----------------------------------------------------------------
        // Stop the internal worker thread so that the queue will not be
        // drained while we are exercising the test.  The worker thread is a
        // private field named "workerThread" in AsyncAppenderBase.
        // -----------------------------------------------------------------
        Field workerThreadField = AsyncAppenderBase.class.getDeclaredField("workerThread");
        workerThreadField.setAccessible(true);
        Thread worker = (Thread) workerThreadField.get(appender);
        if (worker != null) {
            worker.interrupt();          // ask the thread to stop
            worker.join(1000L);          // wait a short time for it to finish
        }

        // Initially the queue is empty, so remaining capacity equals the queue size.
        assertEquals(4, appender.getRemainingCapacity());

        // Add two events and verify the capacity decreases accordingly.
        appender.doAppend("event1");
        assertEquals(3, appender.getRemainingCapacity());

        appender.doAppend("event2");
        assertEquals(2, appender.getRemainingCapacity());

        // Fill the queue completely.
        appender.doAppend("event3");
        appender.doAppend("event4");
        assertEquals(0, appender.getRemainingCapacity());

        // Clean up.
        appender.stop();
    }
}
