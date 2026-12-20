package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AsyncAppenderBase_append_5_STest {

    @Test
    public void testAppend() throws Exception {
        // Create a concrete instance of AsyncAppenderBase for String events
        TestAsyncAppender appender = new TestAsyncAppender();

        // Prepare a tiny queue (capacity 1) so the second event will overflow
        BlockingQueue<String> queue = new LinkedBlockingQueue<>(1);

        // Inject the queue into the appender via reflection.
        // The field name changed in newer Logback versions (queue -> eventQueue),
        // so we try both.
        Field queueField;
        try {
            queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        } catch (NoSuchFieldException e) {
            queueField = AsyncAppenderBase.class.getDeclaredField("eventQueue");
        }
        queueField.setAccessible(true);
        queueField.set(appender, queue);

        // Configure the appender to never block (i.e. it will discard when full)
        Field neverBlockField = AsyncAppenderBase.class.getDeclaredField("neverBlock");
        neverBlockField.setAccessible(true);
        neverBlockField.setBoolean(appender, true);

        // Mark the appender as started (the protected isStarted() check must pass)
        Field startedField = ch.qos.logback.core.AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);

        // First event should be accepted and placed into the queue
        appender.publicAppend("first");

        // Second event should be discarded because the queue is already full
        appender.publicAppend("second");

        // Verify that only the first event is present in the queue
        assertEquals("Queue should contain exactly one element", 1, queue.size());
        assertEquals("The element in the queue should be the first event", "first", queue.peek());
    }

    /**
     * Minimal concrete subclass that simply exposes the protected {@code append} method.
     * The {@code start()} method is overridden to avoid launching the worker thread,
     * because the test manipulates the internal state directly.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        public void start() {
            // Intentionally empty – the test sets the required fields via reflection.
        }

        /** Expose the protected {@code append} method for testing. */
        public void publicAppend(String event) {
            super.append(event);
        }
    }
}
