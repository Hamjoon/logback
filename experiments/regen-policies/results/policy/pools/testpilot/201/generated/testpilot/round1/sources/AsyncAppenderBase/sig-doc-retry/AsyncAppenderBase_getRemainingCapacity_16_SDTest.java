package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_16_SDTest {

    /**
     * Simple concrete implementation of {@link AsyncAppenderBase} that does nothing
     * in the {@code append} method. This allows us to instantiate the abstract class
     * and exercise its queue‑related behaviour.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in the queue capacity handling.
        }
    }

    @Test
    public void testGetRemainingCapacity() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // AsyncAppenderBase requires a Context before it can be started.
        appender.setContext(new ContextBase());

        // Use a tiny queue so the capacity changes are easy to observe.
        appender.setQueueSize(2);
        appender.start();

        try {
            // Initially the queue is empty, so the remaining capacity equals the size.
            assertEquals(
                    "Remaining capacity should equal the configured queue size before any events",
                    2, appender.getRemainingCapacity());

            // Add one event – capacity should drop by one.
            appender.doAppend("first");
            assertEquals(
                    "Remaining capacity should decrease after one event is enqueued",
                    1, appender.getRemainingCapacity());

            // Add a second event – the queue becomes full, capacity is zero.
            appender.doAppend("second");
            assertEquals(
                    "Remaining capacity should be zero when the queue is full",
                    0, appender.getRemainingCapacity());
        } finally {
            // Clean up the background thread started by AsyncAppenderBase.
            appender.stop();
        }
    }
}
