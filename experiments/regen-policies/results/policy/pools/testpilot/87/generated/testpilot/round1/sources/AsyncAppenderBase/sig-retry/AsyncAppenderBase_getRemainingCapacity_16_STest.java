package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_16_STest {

    @Test
    public void testGetRemainingCapacity() throws Exception {
        // Create a concrete AsyncAppenderBase instance (the abstract method append is a no‑op)
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the queue handling logic
            }
        };

        // AsyncAppenderBase needs a Context before it can be started
        appender.setContext(new ContextBase());

        // Configure a small queue so the effect is easy to observe
        appender.setQueueSize(2);
        appender.start();                     // initialises the internal BlockingQueue

        // Use reflection to obtain the internal queue created by start()
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<Object> queue = (BlockingQueue<Object>) queueField.get(appender);
        assertNotNull("blockingQueue should have been initialised by start()", queue);

        // Initially the queue is empty, so remaining capacity must equal the configured size
        assertEquals(2, appender.getRemainingCapacity());

        // Offer one element directly into the queue and verify the capacity drops by one
        assertTrue(queue.offer(new Object()));
        assertEquals(1, appender.getRemainingCapacity());

        // Offer a second element – the queue is now full, remaining capacity should be zero
        assertTrue(queue.offer(new Object()));
        assertEquals(0, appender.getRemainingCapacity());

        // Clean‑up
        appender.stop();
    }
}
