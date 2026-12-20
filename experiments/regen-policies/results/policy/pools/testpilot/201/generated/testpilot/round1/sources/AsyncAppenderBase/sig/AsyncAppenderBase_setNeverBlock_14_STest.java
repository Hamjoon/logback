package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#setNeverBlock(boolean)}.
 */
public class AsyncAppenderBase_setNeverBlock_14_STest {

    // Minimal concrete implementation of the abstract AsyncAppenderBase
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }

    @Test
    public void testSetNeverBlock() throws Exception {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Access the private fields via reflection
        Field neverBlockField = AsyncAppenderBase.class.getDeclaredField("neverBlock");
        neverBlockField.setAccessible(true);
        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. Verify default state (neverBlock == false, queue is LinkedBlockingQueue)
        // -----------------------------------------------------------------
        assertFalse("Default neverBlock should be false", (boolean) neverBlockField.get(appender));
        BlockingQueue<?> defaultQueue = (BlockingQueue<?>) queueField.get(appender);
        assertThat("Default queue should be a LinkedBlockingQueue",
                defaultQueue, instanceOf(LinkedBlockingQueue.class));

        // -----------------------------------------------------------------
        // 2. Enable never‑block mode and verify changes
        // -----------------------------------------------------------------
        appender.setNeverBlock(true);
        assertTrue("neverBlock should be true after setNeverBlock(true)",
                (boolean) neverBlockField.get(appender));
        BlockingQueue<?> nbQueue = (BlockingQueue<?>) queueField.get(appender);
        assertThat("Queue should be a SynchronousQueue when neverBlock is true",
                nbQueue, instanceOf(SynchronousQueue.class));

        // -----------------------------------------------------------------
        // 3. Disable never‑block mode again and verify it reverts
        // -----------------------------------------------------------------
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after setNeverBlock(false)",
                (boolean) neverBlockField.get(appender));
        BlockingQueue<?> revertedQueue = (BlockingQueue<?>) queueField.get(appender);
        assertThat("Queue should revert to a LinkedBlockingQueue when neverBlock is false",
                revertedQueue, instanceOf(LinkedBlockingQueue.class));
    }
}
