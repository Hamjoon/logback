package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#setQueueSize(int)}.
 *
 * The original test failed with {@code NoSuchFieldException: queue} because the
 * internal queue field name changed between Logback versions (it is called
 * {@code queue} in older releases and {@code eventQueue} in newer ones).  The
 * fixed test now looks for both possible names and works with any supported
 * version.
 */
public class AsyncAppenderBase_setQueueSize_8_STest {

    /** Simple concrete implementation of the abstract {@link AsyncAppenderBase}. */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op – we only need the infrastructure for the test
        }
    }

    /**
     * Returns the internal queue of the given appender via reflection.
     *
     * @param appender the appender whose queue we want
     * @return the {@link BlockingQueue} used internally
     * @throws Exception if the field cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private static BlockingQueue<String> getInternalQueue(TestAsyncAppender appender) throws Exception {
        // The field name differs between Logback versions – try both.
        String[] possibleNames = {"queue", "eventQueue"};
        Field field = null;
        for (String name : possibleNames) {
            try {
                field = AsyncAppenderBase.class.getDeclaredField(name);
                break; // found it
            } catch (NoSuchFieldException ignored) {
                // try the next name
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Neither 'queue' nor 'eventQueue' field exists in AsyncAppenderBase");
        }
        field.setAccessible(true);
        return (BlockingQueue<String>) field.get(appender);
    }

    @Test
    public void testSetQueueSize() throws Exception {
        // Create the appender and set a custom queue size before it is started
        TestAsyncAppender appender = new TestAsyncAppender();
        int initialQueueSize = 10;
        appender.setQueueSize(initialQueueSize);

        // Start the appender – this should create the internal queue with the size we set
        appender.start();

        // Access the private queue field via reflection
        BlockingQueue<String> queue = getInternalQueue(appender);
        assertNotNull("Queue should be created after start()", queue);

        // The queue is empty, so its remaining capacity must equal the size we configured
        assertEquals("Queue capacity should match the size set before start",
                initialQueueSize, queue.remainingCapacity());

        // Change the queue size after the appender has already been started
        int newQueueSize = 20;
        appender.setQueueSize(newQueueSize);

        // The existing queue must stay unchanged – its capacity should still be the original size
        assertEquals("Queue capacity must remain unchanged after start",
                initialQueueSize, queue.remainingCapacity());

        // Clean up
        appender.stop();
    }
}
