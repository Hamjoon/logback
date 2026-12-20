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
 *
 * The original test failed because the private field that holds the queue
 * is no longer named {@code queue} in newer Logback versions.  This test
 * discovers the field dynamically (by type) and also respects the fact
 * that the queue is (re)created only when the appender is started.
 */
public class AsyncAppenderBase_setNeverBlock_14_STest {

    /** Minimal concrete implementation of the abstract {@link AsyncAppenderBase}. */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the infrastructure for the test.
        }
    }

    /** Helper that finds the {@link BlockingQueue} field inside {@link AsyncAppenderBase}. */
    private static Field findQueueField() throws NoSuchFieldException {
        for (Field f : AsyncAppenderBase.class.getDeclaredFields()) {
            if (BlockingQueue.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("No BlockingQueue field found in AsyncAppenderBase");
    }

    @Test
    public void testSetNeverBlock() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify default state (neverBlock == false, queue is LinkedBlockingQueue)
        // -----------------------------------------------------------------
        TestAsyncAppender appender = new TestAsyncAppender();

        // the flag is private – access it via reflection
        Field neverBlockField = AsyncAppenderBase.class.getDeclaredField("neverBlock");
        neverBlockField.setAccessible(true);
        Field queueField = findQueueField();

        // start the appender so that the queue gets created
        appender.start();

        assertFalse("Default neverBlock should be false",
                (boolean) neverBlockField.get(appender));

        BlockingQueue<?> defaultQueue = (BlockingQueue<?>) queueField.get(appender);
        assertThat("Default queue should be a LinkedBlockingQueue",
                defaultQueue, instanceOf(LinkedBlockingQueue.class));

        // -----------------------------------------------------------------
        // 2. Enable never‑block mode and verify that a SynchronousQueue is used
        // -----------------------------------------------------------------
        appender.stop();                     // stop to allow re‑creation of the queue
        appender.setNeverBlock(true);        // change the flag
        appender.start();                    // start again – queue is rebuilt

        assertTrue("neverBlock should be true after setNeverBlock(true)",
                (boolean) neverBlockField.get(appender));

        BlockingQueue<?> nbQueue = (BlockingQueue<?>) queueField.get(appender);
        assertThat("Queue should be a SynchronousQueue when neverBlock is true",
                nbQueue, instanceOf(SynchronousQueue.class));

        // -----------------------------------------------------------------
        // 3. Disable never‑block mode again and verify it reverts to LinkedBlockingQueue
        // -----------------------------------------------------------------
        appender.stop();
        appender.setNeverBlock(false);
        appender.start();

        assertFalse("neverBlock should be false after setNeverBlock(false)",
                (boolean) neverBlockField.get(appender));

        BlockingQueue<?> revertedQueue = (BlockingQueue<?>) queueField.get(appender);
        assertThat("Queue should revert to a LinkedBlockingQueue when neverBlock is false",
                revertedQueue, instanceOf(LinkedBlockingQueue.class));

        // clean up
        appender.stop();
    }
}
