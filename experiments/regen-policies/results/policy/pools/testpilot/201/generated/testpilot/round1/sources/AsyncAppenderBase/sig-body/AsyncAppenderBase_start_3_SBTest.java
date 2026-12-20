package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link AsyncAppenderBase#start()} method.
 */
public class AsyncAppenderBase_start_3_SBTest {

    /**
     * Verifies that a correctly configured AsyncAppenderBase starts,
     * creates a worker thread, and initializes the discardingThreshold
     * to {@code queueSize/5}.
     */
    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a concrete AsyncAppenderBase instance and a mock
        // appender to attach.
        // -----------------------------------------------------------------
        TestAsyncAppender appender = new TestAsyncAppender();
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = org.mockito.Mockito.mock(Appender.class);
        appender.addAppender(mockAppender);

        // use a small, deterministic queue size
        int queueSize = 20;
        appender.setQueueSize(queueSize);

        // -----------------------------------------------------------------
        // Act – start the async appender
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // Assert – the appender must be marked as started
        // -----------------------------------------------------------------
        assertTrue("AsyncAppenderBase should be started", appender.isStarted());

        // -----------------------------------------------------------------
        // Assert – a worker thread must have been created and started
        // -----------------------------------------------------------------
        Field workerField = AsyncAppenderBase.class.getDeclaredField("worker");
        workerField.setAccessible(true);
        Thread worker = (Thread) workerField.get(appender);
        assertNotNull("Worker thread should be created", worker);
        assertTrue("Worker thread should be alive after start()", worker.isAlive());

        // -----------------------------------------------------------------
        // Assert – discardingThreshold must be queueSize/5 (default behaviour)
        // -----------------------------------------------------------------
        Field discardingThresholdField = AsyncAppenderBase.class.getDeclaredField("discardingThreshold");
        discardingThresholdField.setAccessible(true);
        int discardingThreshold = (int) discardingThresholdField.get(appender);
        assertEquals("Discarding threshold should default to queueSize/5",
                queueSize / 5, discardingThreshold);
    }

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase}
     * required for testing. The {@code append} method is a no‑op because
     * the test only concerns the {@code start()} lifecycle logic.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – we are not testing event processing here
        }
    }
}
