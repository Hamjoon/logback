package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#getRemainingCapacity()}.
 */
public class AsyncAppenderBase_getRemainingCapacity_15_STest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that
     * discards all events. This allows us to exercise the queue handling
     * logic without needing a real appender.
     */
    private static class DummyAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only care about queue behaviour.
        }
    }

    @Test
    public void testGetRemainingCapacity() {
        // Create a logger context – AsyncAppenderBase expects a non‑null context.
        LoggerContext loggerContext = new LoggerContext();

        // Create the appender with a tiny queue so the effect is easy to observe.
        DummyAsyncAppender appender = new DummyAsyncAppender();
        appender.setContext(loggerContext);   // <-- required for proper start()
        appender.setName("dummy");            // <-- gives the worker thread a name
        appender.setQueueSize(2);   // capacity = 2
        appender.start();          // creates the internal queue

        // Initially the queue is empty, so remaining capacity must equal the size.
        assertEquals("Initial remaining capacity should be 2", 2, appender.getRemainingCapacity());

        // Enqueue one event and verify the capacity decreased by one.
        appender.doAppend(new Object());
        assertEquals("Remaining capacity after one event should be 1", 1, appender.getRemainingCapacity());

        // Enqueue a second event – the queue is now full.
        appender.doAppend(new Object());
        assertEquals("Remaining capacity after two events should be 0", 0, appender.getRemainingCapacity());

        // Clean up.
        appender.stop();
    }
}
