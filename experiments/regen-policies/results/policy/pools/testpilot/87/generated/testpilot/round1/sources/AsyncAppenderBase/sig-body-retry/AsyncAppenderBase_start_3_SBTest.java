package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class AsyncAppenderBase_start_3_SBTest {

    /**
     * Tests the {@link AsyncAppenderBase#start()} method.
     *
     * <p>Two scenarios are covered in a single test method (as required):
     * <ul>
     *   <li>When no appenders are attached the appender must not start and must log an error.</li>
     *   <li>When a valid configuration is supplied the appender must start, initialise its queue,
     *       set the default discarding threshold and launch the worker thread.</li>
     * </ul>
     */
    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // 1. Error case – no attached appenders
        // -------------------------------------------------
        TestAsyncAppender errorCase = new TestAsyncAppender();
        // give the appender a Context so that a StatusManager is available
        errorCase.setContext(new ContextBase());
        errorCase.setQueueSize(5);               // a valid queue size
        errorCase.start();                       // should fail because no appenders

        // the appender must not be marked as started
        assertFalse("Appender should not be started when no appenders are attached", errorCase.isStarted());

        // an error status must have been added
        StatusManager sm1 = errorCase.getStatusManager();
        assertNotNull("StatusManager should have been initialised", sm1);
        List<Status> errors1 = sm1.getCopyOfStatusList();
        boolean foundNoAppenderError = errors1.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("No attached appenders"));
        assertTrue("Expected error about missing appenders", foundNoAppenderError);

        // -------------------------------------------------
        // 2. Normal case – proper configuration
        // -------------------------------------------------
        TestAsyncAppender okCase = new TestAsyncAppender();
        okCase.setContext(new ContextBase());
        okCase.setQueueSize(7);                  // arbitrary positive size

        // attach a dummy appender (mock is sufficient)
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        okCase.addAppender(mockAppender);

        // start the async appender
        okCase.start();

        // it must be marked as started
        assertTrue("Appender should be started with a valid configuration", okCase.isStarted());

        // the worker thread must be alive and a daemon
        Thread worker = (Thread) getPrivateField(okCase, "worker");
        assertNotNull("Worker thread should have been created", worker);
        assertTrue("Worker thread must be alive after start()", worker.isAlive());
        assertTrue("Worker thread must be a daemon", worker.isDaemon());

        // the blocking queue must be instantiated with the correct capacity
        BlockingQueue<?> queue = (BlockingQueue<?>) getPrivateField(okCase, "blockingQueue");
        assertNotNull("BlockingQueue should be initialised", queue);
        // capacity = queueSize; remainingCapacity + size == capacity
        int capacity = (int) getPrivateField(okCase, "queueSize");
        assertEquals("Queue capacity must match the configured queueSize",
                capacity, queue.remainingCapacity() + queue.size());

        // discardingThreshold should default to queueSize / 5
        int discardingThreshold = (int) getPrivateField(okCase, "discardingThreshold");
        int expectedThreshold = capacity / 5;
        assertEquals("Default discardingThreshold should be queueSize/5", expectedThreshold, discardingThreshold);
    }

    /**
     * Simple concrete subclass of {@link AsyncAppenderBase} that works with {@link String} events.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op for testing
        }
    }

    /**
     * Utility method to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
