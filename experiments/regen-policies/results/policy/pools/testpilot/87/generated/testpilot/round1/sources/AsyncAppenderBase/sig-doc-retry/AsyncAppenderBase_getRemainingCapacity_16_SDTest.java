package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_16_SDTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that does nothing
     * in the {@code append} method. This allows us to instantiate the abstract class
     * and exercise its queue‑related behaviour.
     */
    private static class DummyAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queue mechanics.
        }
    }

    @Test
    public void testGetRemainingCapacity() {
        // Create a Logback context – many components (including AsyncAppenderBase)
        // expect a non‑null context before they are started.
        Context context = new ContextBase();

        // Create the appender with a tiny queue so the capacity changes are easy to observe.
        DummyAsyncAppender appender = new DummyAsyncAppender();
        appender.setContext(context);   // <-- important for proper initialization
        appender.setQueueSize(2);       // queue capacity = 2
        appender.start();               // creates the internal BlockingQueue

        // Initially the queue is empty, so the remaining capacity must equal the queue size.
        assertEquals("Remaining capacity should be equal to queueSize after start()", 2,
                appender.getRemainingCapacity());

        // Add a single event – the remaining capacity must decrease by one.
        appender.doAppend(new Object());
        assertEquals("Remaining capacity should decrease after one event is queued", 1,
                appender.getRemainingCapacity());

        // Add a second event – the queue becomes full, remaining capacity is zero.
        appender.doAppend(new Object());
        assertEquals("Remaining capacity should be zero when the queue is full", 0,
                appender.getRemainingCapacity());

        // Clean up the worker thread to avoid side effects on other tests.
        appender.stop();
    }
}
