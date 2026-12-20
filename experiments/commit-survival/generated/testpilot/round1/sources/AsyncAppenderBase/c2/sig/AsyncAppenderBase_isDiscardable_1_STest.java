package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import java.util.concurrent.BlockingQueue;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AsyncAppenderBase_isDiscardable_1_STest {

    // Concrete subclass exposing the protected isDiscardable method
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        // required abstract method – no‑op for this test
        @Override
        protected void append(Object eventObject) {
            // no operation
        }

        // expose the protected method for testing
        boolean callIsDiscardable(Object event) {
            return super.isDiscardable(event);
        }
    }

    // Helper to replace the internal queue with a mock
    private static void setQueue(TestAsyncAppender appender, BlockingQueue<Object> mockQueue) throws Exception {
        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(appender, mockQueue);
    }

    @Test
    public void testIsDiscardable() throws Exception {
        TestAsyncAppender appender = new TestAsyncAppender();

        // -----------------------------------------------------------------
        // 1. discardingThreshold == 0  → always false
        // -----------------------------------------------------------------
        appender.setDiscardingThreshold(0);
        BlockingQueue<Object> dummyQueue = mock(BlockingQueue.class);
        when(dummyQueue.remainingCapacity()).thenReturn(0);
        setQueue(appender, dummyQueue);
        assertFalse("When discardingThreshold is 0, isDiscardable must return false",
                appender.callIsDiscardable(new Object()));

        // -----------------------------------------------------------------
        // 2. discardingThreshold > 0 and queue remaining capacity < threshold → true
        // -----------------------------------------------------------------
        appender.setDiscardingThreshold(10);
        BlockingQueue<Object> lowCapacityQueue = mock(BlockingQueue.class);
        when(lowCapacityQueue.remainingCapacity()).thenReturn(5); // less than threshold
        setQueue(appender, lowCapacityQueue);
        assertTrue("When remaining capacity is below the discardingThreshold, event should be discardable",
                appender.callIsDiscardable(new Object()));

        // -----------------------------------------------------------------
        // 3. discardingThreshold > 0 and queue remaining capacity >= threshold → false
        // -----------------------------------------------------------------
        BlockingQueue<Object> sufficientCapacityQueue = mock(BlockingQueue.class);
        when(sufficientCapacityQueue.remainingCapacity()).thenReturn(15); // greater than threshold
        setQueue(appender, sufficientCapacityQueue);
        assertFalse("When remaining capacity meets/exceeds the discardingThreshold, event must not be discardable",
                appender.callIsDiscardable(new Object()));
    }
}
