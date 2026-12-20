package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#setQueueSize(int)}.
 */
public class AsyncAppenderBase_setQueueSize_7_STest {

    @Test
    public void testSetQueueSize() throws Exception {
        // Create a spy so we can verify that addError is invoked for illegal values
        AsyncAppenderBase<String> appender = Mockito.spy(new AsyncAppenderBase<String>() {});

        // 1. Illegal queue size (<=0) should trigger an error and leave the internal size unchanged
        appender.setQueueSize(0);
        Mockito.verify(appender).addError(Mockito.matches("Invalid queueSize.*"));

        // 2. Set a legal queue size and start the appender
        final int expectedSize = 5;
        appender.setQueueSize(expectedSize);
        appender.start();

        // 3. Use reflection to obtain the private queue created during start()
        java.lang.reflect.Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<String> queue = (BlockingQueue<String>) queueField.get(appender);
        assertNotNull("Queue should have been created after start()", queue);

        // 4. Verify that the queue respects the size we set:
        //    - we can insert exactly `expectedSize` elements,
        //    - the next insertion must fail (queue is full).
        for (int i = 0; i < expectedSize; i++) {
            assertTrue("Queue should accept element " + i, queue.offer("msg-" + i));
        }
        assertFalse("Queue should be full after " + expectedSize + " elements", queue.offer("overflow"));

        // Clean up
        appender.stop();
    }
}
