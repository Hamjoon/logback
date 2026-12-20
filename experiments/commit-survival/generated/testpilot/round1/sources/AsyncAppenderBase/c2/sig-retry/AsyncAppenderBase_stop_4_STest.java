package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#stop()}.
 */
public class AsyncAppenderBase_stop_4_STest {

    @Test
    public void testStop() {
        // Create an AsyncAppenderBase instance with a no‑op processing loop
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>() {
            @Override
            protected void appendLoopOnAppenders(String eventObject) {
                // No actual appender processing – we only care about stop()
            }
        };

        // Attach a mock appender so we can verify that it is stopped
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("MOCK");
        async.addAppender(mockAppender);

        // Start the async appender (this creates the worker thread)
        async.start();
        assertTrue("AsyncAppenderBase should be started", async.isStarted());

        // Enqueue a single event (the worker thread may or may not consume it;
        // the test does not depend on the queue state)
        async.doAppend("test-event");

        // Stop the async appender – this should interrupt the worker thread,
        // clear the queue and stop attached appenders
        async.stop();

        // Verify that the attached mock appender received a stop() call exactly once
        Mockito.verify(mockAppender, Mockito.times(1)).stop();

        // After stop() the appender must report that it is no longer started
        assertFalse("AsyncAppenderBase should be stopped", async.isStarted());
    }
}
