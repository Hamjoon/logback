package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AsyncAppenderBase_isDiscardable_1_STest {

    /**
     * Concrete subclass that simply exposes the protected {@code isDiscardable}
     * method so that it can be called from the test.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        /** expose the protected method for testing */
        boolean callIsDiscardable(Object event) {
            return super.isDiscardable(event);
        }
    }

    /**
     * Replaces the internal queue of an {@link AsyncAppenderBase} instance with a
     * mock.  The implementation is defensive: it looks for a field of type
     * {@link BlockingQueue} (the name of the field changed between Logback
     * versions – it used to be {@code queue}, later {@code eventQueue}).
     *
     * @param appender   the appender whose queue should be replaced
     * @param mockQueue  the mock queue to inject
     * @throws Exception if the reflective access fails
     */
    private static void setQueue(TestAsyncAppender appender,
                                 BlockingQueue<Object> mockQueue) throws Exception {
        Field queueField = null;
        // try the historic name first
        try {
            queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        } catch (NoSuchFieldException ignored) {
            // fall‑back to the newer name
            for (Field f : AsyncAppenderBase.class.getDeclaredFields()) {
                if (BlockingQueue.class.isAssignableFrom(f.getType())) {
                    queueField = f;
                    break;
                }
            }
        }

        if (queueField == null) {
            throw new NoSuchFieldException(
                    "Unable to locate a BlockingQueue field in AsyncAppenderBase");
        }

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
        // the actual capacity value does not matter when threshold is 0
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
