package ch.qos.logback.core;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_STest {

    /**
     * Concrete subclass that simply exposes the protected {@code isDiscardable} method.
     * The generic type is {@code Object} because we do not depend on Logback‑classic
     * classes in this test.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        public void start() {
            // invoke the protected start() to initialise the internal queue
            super.start();
        }

        /** Exposes the protected {@code isDiscardable} method for testing. */
        public boolean exposeIsDiscardable(Object e) {
            return super.isDiscardable(e);
        }
    }

    @Test
    public void testIsDiscardable() throws Exception {
        // -----------------------------------------------------------------
        // 1. Initialise the appender with a tiny queue and a non‑zero
        //    discarding threshold (the exact value is irrelevant for this
        //    test because we are not using Logback‑classic events).
        // -----------------------------------------------------------------
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(1);                     // queue capacity = 1
        appender.setDiscardingThreshold(100);        // any positive value
        appender.start();

        // -----------------------------------------------------------------
        // 2. Replace the internal queue with a known implementation that is
        //    already full.  This forces {@code queue.remainingCapacity() == 0}
        //    inside {@code isDiscardable}.
        // -----------------------------------------------------------------
        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);

        BlockingQueue<Object> fullQueue = new ArrayBlockingQueue<>(1);
        // fill the queue
        fullQueue.offer(new Object());

        // inject the full queue into the appender
        queueField.set(appender, fullQueue);

        // -----------------------------------------------------------------
        // 3. Because the events we pass are plain {@code Object}s (they do
        //    NOT implement {@code ch.qos.logback.classic.spi.ILoggingEvent}),
        //    the {@code instanceof ILoggingEvent} check inside
        //    {@code AsyncAppenderBase.isDiscardable} will be false.
        //    Consequently the method must return {@code false}
        //    irrespective of the queue state or the discarding threshold.
        // -----------------------------------------------------------------
        Object dummyEvent1 = new Object();
        assertFalse("Non‑ILoggingEvent objects should never be discardable",
                appender.exposeIsDiscardable(dummyEvent1));

        Object dummyEvent2 = new Object();
        assertFalse("Non‑ILoggingEvent objects should never be discardable",
                appender.exposeIsDiscardable(dummyEvent2));

        // -----------------------------------------------------------------
        // 4. Reset the discarding threshold to zero (which disables discarding)
        //    and verify the behaviour is unchanged.
        // -----------------------------------------------------------------
        appender.setDiscardingThreshold(0);
        Object dummyEvent3 = new Object();
        assertFalse("With discardingThreshold=0, no event should be discardable",
                appender.exposeIsDiscardable(dummyEvent3));

        // -----------------------------------------------------------------
        // 5. Clean up.
        // -----------------------------------------------------------------
        appender.stop();
    }
}
