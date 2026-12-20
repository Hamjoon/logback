package ch.qos.logback.core;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_STest {

    // Concrete subclass that exposes the protected isDiscardable method
    private static class TestAsyncAppender extends AsyncAppenderBase<ILoggingEvent> {
        @Override
        public void start() {
            // use the protected start to initialise the queue
            super.start();
        }

        public boolean exposeIsDiscardable(ILoggingEvent e) {
            return super.isDiscardable(e);
        }
    }

    @Test
    public void testIsDiscardable() throws Exception {
        // Create the appender and configure it
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(1);                     // small queue to force full condition
        appender.setDiscardingThreshold(Level.INFO_INT); // discard events below INFO
        appender.start();

        // Obtain the private queue field and fill it so that remainingCapacity == 0
        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<ILoggingEvent> queue = (BlockingQueue<ILoggingEvent>) queueField.get(appender);
        // Replace with a known implementation to guarantee behaviour
        BlockingQueue<ILoggingEvent> fullQueue = new ArrayBlockingQueue<>(1);
        ILoggingEvent filler = Mockito.mock(ILoggingEvent.class);
        fullQueue.offer(filler); // now the queue is full
        queueField.set(appender, fullQueue);

        // Mock a DEBUG level event (should be discardable because DEBUG < INFO)
        ILoggingEvent debugEvent = Mockito.mock(ILoggingEvent.class);
        Mockito.when(debugEvent.getLevel()).thenReturn(Level.DEBUG);
        assertTrue("DEBUG event should be discardable when queue is full and threshold is INFO",
                appender.exposeIsDiscardable(debugEvent));

        // Mock a WARN level event (should NOT be discardable because WARN >= INFO)
        ILoggingEvent warnEvent = Mockito.mock(ILoggingEvent.class);
        Mockito.when(warnEvent.getLevel()).thenReturn(Level.WARN);
        assertFalse("WARN event should NOT be discardable even when queue is full",
                appender.exposeIsDiscardable(warnEvent));

        // Reset discarding threshold to 0 (no discarding) and verify behaviour
        appender.setDiscardingThreshold(0);
        // Queue is still full, but threshold disables discarding
        ILoggingEvent anotherDebug = Mockito.mock(ILoggingEvent.class);
        Mockito.when(anotherDebug.getLevel()).thenReturn(Level.DEBUG);
        assertFalse("With discardingThreshold=0, no event should be discardable",
                appender.exposeIsDiscardable(anotherDebug));

        appender.stop();
    }
}
