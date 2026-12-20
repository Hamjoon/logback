package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code start()} method of {@link AsyncAppenderBase}.
 */
public class AsyncAppenderBase_start_3_STest {

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete AsyncAppenderBase (the class is abstract) with a
        //    no‑op append implementation.
        // --------------------------------------------------------------------
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op – we only care about start()
            }
        };
        appender.setName("testAppender");

        // --------------------------------------------------------------------
        // 2. Provide a Context – required for Logback components to start.
        // --------------------------------------------------------------------
        Context context = new ContextBase();
        appender.setContext(context);

        // --------------------------------------------------------------------
        // 3. Verify the appender is not started before invoking start().
        // --------------------------------------------------------------------
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // --------------------------------------------------------------------
        // 4. Call start() – this should initialise the queue, create and start
        //    the worker thread and finally mark the appender as started.
        // --------------------------------------------------------------------
        appender.start();

        // --------------------------------------------------------------------
        // 5. Basic state checks.
        // --------------------------------------------------------------------
        assertTrue("Appender should be marked as started", appender.isStarted());

        // --------------------------------------------------------------------
        // 6. Use reflection to obtain the private 'worker' field and verify its
        //    characteristics.
        // --------------------------------------------------------------------
        Field workerField = AsyncAppenderBase.class.getDeclaredField("worker");
        workerField.setAccessible(true);
        Thread worker = (Thread) workerField.get(appender);
        assertNotNull("Worker thread must be created", worker);
        assertTrue("Worker thread must be alive after start()", worker.isAlive());
        assertTrue("Worker thread must be a daemon thread", worker.isDaemon());

        // --------------------------------------------------------------------
        // 7. Use reflection to obtain the private 'queue' field and verify that
        //    it has been initialised with a LinkedBlockingQueue.
        // --------------------------------------------------------------------
        Field queueField = AsyncAppenderBase.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        BlockingQueue<?> queue = (BlockingQueue<?>) queueField.get(appender);
        assertNotNull("Queue must be initialised", queue);
        assertThat("Queue implementation should be LinkedBlockingQueue",
                queue.getClass().getSimpleName(), Matchers.equalTo("LinkedBlockingQueue"));

        // --------------------------------------------------------------------
        // 8. A second call to start() must be a no‑op – the same worker instance
        //    should remain.
        // --------------------------------------------------------------------
        Thread oldWorker = worker;
        appender.start(); // second start – should not replace the worker
        Thread workerAfterSecondStart = (Thread) workerField.get(appender);
        assertSame("Worker thread must remain the same after a second start()", oldWorker, workerAfterSecondStart);
    }
}
