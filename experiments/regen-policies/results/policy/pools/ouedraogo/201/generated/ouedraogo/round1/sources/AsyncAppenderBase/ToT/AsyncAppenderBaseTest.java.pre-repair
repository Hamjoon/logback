package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Comprehensive JUnit‑4 test suite for {@link AsyncAppenderBase}.
 *
 * The suite follows the “three experts” storyline: each test method
 * focuses on a distinct public behaviour (start/stop/append, queue
 * thresholds, configuration, appender management, worker flushing,
 * never‑block mode, etc.).  All objects are real concrete instances –
 * no Mockito or other mocking frameworks are used for library classes,
 * in accordance with the requirements.
 */
public class AsyncAppenderBaseTest {

    /**
     * Simple concrete {@link Appender} that stores received events in a list.
     * It extends {@link UnsynchronizedAppenderBase} so that all LifeCycle
     * and ContextAware plumbing is already implemented.
     */
    static class ListAppender extends UnsynchronizedAppenderBase<String> {
        private final List<String> events = Collections.synchronizedList(new ArrayList<String>());

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }

        List<String> getEvents() {
            return events;
        }
    }

    /**
     * Subclass of {@link AsyncAppenderBase} that makes some events discardable.
     * An event whose text starts with the prefix “DISCARD” is considered
     * discardable.
     */
    static class DiscardableAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected boolean isDiscardable(String eventObject) {
            return eventObject != null && eventObject.startsWith("DISCARD");
        }
    }

    /**
     * Helper that waits until a condition becomes true or a timeout expires.
     */
    private static void awaitCondition(Callable<Boolean> condition, long timeoutMs) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (condition.call()) {
                return;
            }
            Thread.sleep(10);
        }
        fail("Condition not met within timeout");
    }

    // -------------------------------------------------------------------------
    // 1. start() – basic start and error handling
    // -------------------------------------------------------------------------

    @Test
    public void testStartFailsWhenNoAppenderAttached() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        async.start();
        // No appender attached → should not be started
        assertFalse("AsyncAppenderBase should not be started when no appender is attached", async.isStarted());
    }

    @Test
    public void testStartInitialisesQueueAndWorker() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        ListAppender appender = new ListAppender();
        async.addAppender(appender);
        async.setQueueSize(8);
        async.start();

        assertTrue("AsyncAppenderBase must be started after successful start()", async.isStarted());
        assertEquals("Queue size must be honoured", 8, async.getQueueSize());
        // Worker thread is a daemon and should be alive after start()
        Thread worker = getWorkerThread(async);
        assertNotNull("Worker thread must exist after start()", worker);
        assertTrue("Worker thread must be alive after start()", worker.isAlive());
        // Queue should be empty initially
        assertEquals(0, async.getNumberOfElementsInQueue());
    }

    @Test
    public void testStartRejectsInvalidQueueSize() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        ListAppender appender = new ListAppender();
        async.addAppender(appender);
        async.setQueueSize(0); // illegal size
        async.start();
        assertFalse("AsyncAppenderBase must not start with queueSize < 1", async.isStarted());
    }

    // -------------------------------------------------------------------------
    // 2. append() – normal flow and discarding behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testAppendQueuesEventWhenBelowThreshold() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        ListAppender appender = new ListAppender();
        async.addAppender(appender);
        async.setQueueSize(4);
        async.start();

        async.doAppend("msg1");
        async.doAppend("msg2");

        // Events are queued, not yet delivered (worker may have already processed,
        // but we can safely assert that at least they have been placed in the queue)
        assertTrue("Queue should contain at least one element", async.getNumberOfElementsInQueue() >= 1);

        // Wait for worker to flush them
        awaitCondition(() -> appender.getEvents().size() == 2, 2000);
        assertEquals(Arrays.asList("msg1", "msg2"), appender.getEvents());
    }

    @Test
    public void testDiscardableEventIsDroppedWhenQueueNearThreshold() throws Exception {
        // Queue size 5 → discardingThreshold = 1 (5/5)
        DiscardableAsyncAppender async = new DiscardableAsyncAppender();
        ListAppender appender = new ListAppender();
        async.addAppender(appender);
        async.setQueueSize(5);
        async.start();

        // Fill the queue to leave exactly 0 remaining capacity (threshold reached)
        for (int i = 0; i < 4; i++) {
            async.doAppend("normal-" + i);
        }

        // At this point remainingCapacity == 0, discardingThreshold == 1,
        // so isQueueBelowDiscardingThreshold() is true.
        assertTrue("Queue must be below discarding threshold", async.isQueueBelowDiscardingThreshold());

        // Discardable event should be ignored
        async.doAppend("DISCARD-this");

        // Non‑discardable event should still be queued
        async.doAppend("normal-last");

        // Wait for worker to process everything that was accepted
        awaitCondition(() -> appender.getEvents().size() == 5, 2000);
        List<String> expected = Arrays.asList("normal-0", "normal-1", "normal-2", "normal-3", "normal-last");
        assertEquals(expected, appender.getEvents());
    }

    // -------------------------------------------------------------------------
    // 3. neverBlock mode – offer() vs put()
    // -------------------------------------------------------------------------

    @Test
    public void testNeverBlockOffersAndDropsWhenFull() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        ListAppender appender = new ListAppender();
        async.addAppender(appender);
        async.setQueueSize(2);
        async.setNeverBlock(true);
        async.start();

        // Queue capacity is 2; three events will be offered. The third must be dropped.
        async.doAppend("first");
        async.doAppend("second");
        async.doAppend("third"); // this one should be silently dropped

        // Wait for worker to process the two that were accepted
        awaitCondition(() -> appender.getEvents().size() == 2, 2000);
        List<String> expected = Arrays.asList("first", "second");
        assertEquals(expected, appender.getEvents());

        // Verify that the third event never reached the appender
        assertFalse(appender.getEvents().contains("third"));
    }

    // -------------------------------------------------------------------------
    // 4. getRemainingCapacity / getNumberOfElementsInQueue
    // -------------------------------------------------------------------------

    @Test
    public void testQueueCapacityReporting() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        ListAppender appender = new ListAppender();
        async.addAppender(appender);
        async.setQueueSize(3);
        async.start();

        assertEquals(3, async.getRemainingCapacity());
        async.doAppend("a");
        async.doAppend("b");
        assertEquals(1, async.getRemainingCapacity());
        assertEquals(2, async.getNumberOfElementsInQueue());

        // Wait for worker to flush
        awaitCondition(() -> async.getNumberOfElementsInQueue() == 0, 2000);
        assertEquals(3, async.getRemainingCapacity());
    }

    // -------------------------------------------------------------------------
    // 5. addAppender – only one appender allowed
    // -------------------------------------------------------------------------

    @Test
    public void testAddAppenderAcceptsOnlyFirst() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        ListAppender first = new ListAppender();
        first.setName("first");
        ListAppender second = new ListAppender();
        second.setName("second");

        async.addAppender(first);
        async.addAppender(second); // should be ignored

        // iterator should contain only the first appender
        Iterator<Appender<String>> it = async.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals(first, it.next());
        assertFalse(it.hasNext());

        // getAppender by name works for first, returns null for second
        assertEquals(first, async.getAppender("first"));
        assertNull(async.getAppender("second"));
    }

    // -------------------------------------------------------------------------
    // 6. isAttached / detachAppender / detachAndStopAllAppenders
    // -------------------------------------------------------------------------

    @Test
    public void testDetachAndStopAllAppenders() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        ListAppender appender = new ListAppender();
        appender.setName("myAppender");
        async.addAppender(appender);
        async.start();

        async.doAppend("msg");
        awaitCondition(() -> appender.getEvents().size() == 1, 2000);
        assertTrue(async.isAttached(appender));

        async.detachAndStopAllAppenders();
        // After detaching, iterator should be empty
        assertFalse(async.iteratorForAppenders().hasNext());

        // Subsequent appends must be ignored because there is no attached appender
        async.doAppend("msg2");
        Thread.sleep(100); // give worker a chance
        assertEquals(1, appender.getEvents().size()); // still only the first message
    }

    @Test
    public void testDetachAppenderByReferenceAndByName() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        ListAppender appender = new ListAppender();
        appender.setName("app1");
        async.addAppender(appender);
        async.start();

        assertTrue(async.isAttached(appender));

        // detach by reference
        boolean removed = async.detachAppender(appender);
        assertTrue("detachAppender(Appender) must return true", removed);
        assertFalse(async.isAttached(appender));

        // re‑attach for name‑based test
        async.addAppender(appender);
        assertTrue(async.isAttached(appender));

        // detach by name
        boolean removedByName = async.detachAppender("app1");
        assertTrue("detachAppender(String) must return true", removedByName);
        assertFalse(async.isAttached(appender));
    }

    // -------------------------------------------------------------------------
    // 7. stop() – graceful shutdown and flushing
    // -------------------------------------------------------------------------

    @Test
    public void testStopFlushesRemainingEvents() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        ListAppender appender = new ListAppender();
        async.addAppender(appender);
        async.setQueueSize(10);
        async.start();

        // Push several events but do not wait for worker to consume them
        async.doAppend("e1");
        async.doAppend("e2");
        async.doAppend("e3");
        // At this point the queue likely still holds the events

        // Stop the appender – it must flush remaining items before exiting
        async.stop();

        // After stop(), all events must have been delivered
        List<String> expected = Arrays.asList("e1", "e2", "e3");
        assertEquals(expected, appender.getEvents());

        // Worker thread must have terminated
        Thread worker = getWorkerThread(async);
        assertNotNull(worker);
        assertFalse("Worker thread must be terminated after stop()", worker.isAlive());
    }

    @Test
    public void testStopRespectsMaxFlushTime() throws Exception {
        // Create a custom appender that deliberately sleeps in its append()
        class SlowAppender extends UnsynchronizedAppenderBase<String> {
            private final List<String> events = Collections.synchronizedList(new ArrayList<>());
            @Override
            protected void append(String eventObject) {
                try {
                    // Simulate a long processing time
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {
                }
                events.add(eventObject);
            }

            List<String> getEvents() { return events; }
        }

        AsyncAppenderBase<String> async = new AsyncAppenderBase<String>();
        SlowAppender slow = new SlowAppender();
        async.addAppender(slow);
        async.setQueueSize(2);
        async.setMaxFlushTime(500); // shorter than the sleep
        async.start();

        async.doAppend("slow1");
        async.doAppend("slow2");

        // Stop should return after maxFlushTime and log a warning (we just verify termination)
        long start = System.currentTimeMillis();
        async.stop();
        long elapsed = System.currentTimeMillis() - start;

        assertTrue("stop() should return after approximately maxFlushTime", elapsed >= 500);
        // Because the worker was interrupted, it may have processed 0 or 1 events.
        // The key is that stop() does not block indefinitely.
        assertTrue(slow.getEvents().size() <= 2);
    }

    // -------------------------------------------------------------------------
    // Utility – reflection to fetch the internal worker thread
    // -------------------------------------------------------------------------

    /**
     * Retrieves the {@link AsyncAppenderBase.Worker} thread via reflection.
     */
    private static Thread getWorkerThread(AsyncAppenderBase<?> async) {
        try {
            java.lang.reflect.Field workerField = AsyncAppenderBase.class.getDeclaredField("worker");
            workerField.setAccessible(true);
            Object workerObj = workerField.get(async);
            if (workerObj instanceof Thread) {
                return (Thread) workerObj;
            }
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
