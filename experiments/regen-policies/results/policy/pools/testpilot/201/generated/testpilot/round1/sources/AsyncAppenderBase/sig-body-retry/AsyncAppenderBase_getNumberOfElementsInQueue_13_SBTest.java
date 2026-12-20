package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Test for {@link AsyncAppenderBase#getNumberOfElementsInQueue()}.
 */
public class AsyncAppenderBase_getNumberOfElementsInQueue_13_SBTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that works with {@link String} events.
     */
    private static class StringAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we only need the queue handling, not actual downstream appending.
        }
    }

    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        // Create a Logback context – AsyncAppenderBase needs a context before it can initialise its queue.
        ContextBase context = new ContextBase();

        // Create and configure the appender.
        StringAsyncAppender appender = new StringAsyncAppender();
        appender.setContext(context);   // <-- important for proper initialisation
        appender.setName("test");       // optional but good practice
        appender.setQueueSize(10);      // ensure enough capacity for the test
        appender.start();               // initialises the internal BlockingQueue

        // Obtain the protected 'blockingQueue' field via reflection.
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<String> queue = (BlockingQueue<String>) queueField.get(appender);

        // Populate the queue with three elements.
        queue.put("first");
        queue.put("second");
        queue.put("third");

        // Verify that the size reported by the method matches the actual queue size.
        assertEquals(3, appender.getNumberOfElementsInQueue());

        // Remove one element and check the size again.
        queue.take();
        assertEquals(2, appender.getNumberOfElementsInQueue());

        // Clean up.
        appender.stop();
    }
}
