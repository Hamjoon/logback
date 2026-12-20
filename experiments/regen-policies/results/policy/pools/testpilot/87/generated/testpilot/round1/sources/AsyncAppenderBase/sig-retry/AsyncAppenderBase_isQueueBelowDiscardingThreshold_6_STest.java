package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

/**
 * Tests for {@link AsyncAppenderBase#isQueueBelowDiscardingThreshold()}.
 */
public class AsyncAppenderBase_isQueueBelowDiscardingThreshold_6_STest {

    @Test
    public void testIsQueueBelowDiscardingThreshold() throws Exception {
        // Create a minimal concrete AsyncAppenderBase instance.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we only need the queue logic.
            }
        };

        // Configure the appender.
        appender.setQueueSize(10);          // capacity of the internal queue
        appender.setDiscardingThreshold(0); // initial threshold
        appender.start();                   // creates the internal queue

        // Obtain the protected 'queue' field via reflection.
        BlockingQueue<Object> queue = getQueueViaReflection(appender);

        // -----------------------------------------------------------------
        // 1. discardingThreshold == 0  → should always return false.
        // -----------------------------------------------------------------
        queue.clear();
        assertThat(
                "When discardingThreshold is 0 the method must return false",
                appender.isQueueBelowDiscardingThreshold(),
                Matchers.is(false));

        // -----------------------------------------------------------------
        // 2. discardingThreshold > 0 and queue size < threshold → true.
        // -----------------------------------------------------------------
        appender.setDiscardingThreshold(5);
        queue.clear();
        for (int i = 0; i < 3; i++) {
            queue.offer(new Object()); // size = 3 (< 5)
        }
        assertThat(
                "Queue size (3) is below threshold (5) → true",
                appender.isQueueBelowDiscardingThreshold(),
                Matchers.is(true));

        // -----------------------------------------------------------------
        // 3. discardingThreshold > 0 and queue size >= threshold → false.
        // -----------------------------------------------------------------
        for (int i = 0; i < 2; i++) {
            queue.offer(new Object()); // size becomes 5 (== threshold)
        }
        assertThat(
                "Queue size (5) is not below threshold (5) → false",
                appender.isQueueBelowDiscardingThreshold(),
                Matchers.is(false));

        // Clean up.
        appender.stop();
    }

    /**
     * Retrieves the protected {@code queue} field from an {@link AsyncAppenderBase}
     * instance using reflection.
     */
    @SuppressWarnings("unchecked")
    private static BlockingQueue<Object> getQueueViaReflection(AsyncAppenderBase<Object> appender)
            throws Exception {
        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        return (BlockingQueue<Object>) queueField.get(appender);
    }
}
