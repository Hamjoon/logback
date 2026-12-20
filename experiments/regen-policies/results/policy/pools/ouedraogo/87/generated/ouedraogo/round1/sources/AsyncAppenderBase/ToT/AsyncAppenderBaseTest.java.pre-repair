package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AsyncAppenderBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Lifecycle (start / stop) handling and error conditions.</li>
 *   <li>Queue behaviour (capacity, discarding, never‑block mode).</li>
 *   <li>Appender management (add, detach, iterator).</li>
 *   <li>Worker thread flushing semantics.</li>
 *   <li>Public getters / setters.</li>
 * </ul>
 *
 * All test helpers are concrete classes defined inside this file – no
 * external mocking frameworks are used for Logback classes, complying with the
 * constraint to construct real objects.
 */
public class AsyncAppenderBaseTest {

    /** Simple concrete {@link Appender} that records received events. */
    private static class ListAppender implements Appender<String>, LifeCycle, ContextAware {

        private final List<String> events = new ArrayList<>();
        private String name;
        private boolean started = false;
        private Context context;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override public void doAppend(String event) throws LogbackException {
            // UnsynchronizedAppenderBase would call append(event) after filtering.
            // For the test we simply record the event.
            events.add(event);
        }

        public List<String> getEvents() {
            return events;
        }
    }

    /** A subclass that makes every event discardable – used to test the
     *  discarding logic. */
    private static class DiscardableAsyncAppender extends AsyncAppenderBase<String> {
        @Override protected boolean isDiscardable(String eventObject) {
            return true;
        }
    }

    private AsyncAppenderBase<String> asyncAppender;
    private ListAppender listAppender;

    @Before
    public void setUp() {
        asyncAppender = new AsyncAppenderBase<>();
        listAppender = new ListAppender();
        listAppender.setName("LIST");
    }

    @After
    public void tearDown() {
        // Ensure the async appender is stopped after each test to avoid stray threads.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    /** --------------------------------------------------------------------
     *  1.  start() without any attached appender must fail and not start the
     *      worker thread.
     * -------------------------------------------------------------------- */
    @Test
    public void startFailsWhenNoAppenderAttached() {
        asyncAppender.start();
        assertFalse("AsyncAppender should not be started when no appender is attached", asyncAppender.isStarted());

        // The worker thread should not have been started – its state is NEW.
        Thread worker = asyncAppender.worker;
        assertEquals("Worker thread should not have been started", Thread.State.NEW, worker.getState());
    }

    /** --------------------------------------------------------------------
     *  2.  Normal start with a single attached appender.
     * -------------------------------------------------------------------- */
    @Test
    public void normalStartInitialisesQueueAndWorker() throws InterruptedException {
        asyncAppender.addAppender(listAppender);
        asyncAppender.setQueueSize(10);
        asyncAppender.start();

        assertTrue("AsyncAppender should be started", asyncAppender.isStarted());
        assertEquals("Queue size should be as configured", 10, asyncAppender.getQueueSize());
        assertEquals("Discarding threshold should be queueSize/5", 2, asyncAppender.getDiscardingThreshold());

        Thread worker = asyncAppender.worker;
        // Give the worker a tiny moment to transition to RUNNABLE.
        TimeUnit.MILLISECONDS.sleep(50);
        assertTrue("Worker thread should be alive after start", worker.isAlive());
        assertEquals("Worker must be a daemon thread", true, worker.isDaemon());
    }

    /** --------------------------------------------------------------------
     *  3.  Append when the queue is below discarding threshold and the event
     *      is discardable – the event must be ignored.
     * -------------------------------------------------------------------- */
    @Test
    public void discardableEventIsDroppedWhenQueueBelowThreshold() {
        DiscardableAsyncAppender discardableAppender = new DiscardableAsyncAppender();
        discardableAppender.addAppender(listAppender);
        discardableAppender.setQueueSize(5); // threshold = 1
        discardableAppender.start();

        // Queue is empty -> remainingCapacity == 5, which is < threshold? No.
        // Fill the queue to make remainingCapacity = 0 (threshold = 1, so condition true)
        for (int i = 0; i < 5; i++) {
            discardableAppender.append("event-" + i);
        }

        // Now the queue is full; remainingCapacity = 0 < discardingThreshold (1)
        discardableAppender.append("shouldBeDiscarded");
        assertEquals("Queue should still contain only the 5 initially added events",
                5, discardableAppender.getNumberOfElementsInQueue());

        discardableAppender.stop();
    }

    /** --------------------------------------------------------------------
     *  4.  neverBlock == true causes the appender to use offer() (non‑blocking)
     *      and silently drop events that cannot be queued.
     * -------------------------------------------------------------------- */
    @Test
    public void neverBlockDropsEventsWhenQueueFull() {
        asyncAppender.addAppender(listAppender);
        asyncAppender.setQueueSize(2);
        asyncAppender.setNeverBlock(true);
        asyncAppender.start();

        asyncAppender.append("first");
        asyncAppender.append("second");
        // Queue is now full; the third event will be offered and rejected.
        asyncAppender.append("third");

        // Allow worker to process a little.
        waitForWorkerToDrain();

        // Only the first two events should have reached the downstream appender.
        List<String> received = listAppender.getEvents();
        assertEquals("Only two events should be delivered", 2, received.size());
        assertTrue(received.contains("first"));
        assertTrue(received.contains("second"));
        assertFalse(received.contains("third"));
    }

    /** --------------------------------------------------------------------
     *  5.  getRemainingCapacity reflects the queue state.
     * -------------------------------------------------------------------- */
    @Test
    public void remainingCapacityReflectsQueueUsage() {
        asyncAppender.addAppender(listAppender);
        asyncAppender.setQueueSize(3);
        asyncAppender.start();

        assertEquals(3, asyncAppender.getRemainingCapacity());

        asyncAppender.append("a");
        assertEquals(2, asyncAppender.getRemainingCapacity());

        asyncAppender.append("b");
        asyncAppender.append("c");
        assertEquals(0, asyncAppender.getRemainingCapacity());
    }

    /** --------------------------------------------------------------------
     *  6.  addAppender() accepts only a single appender.
     * -------------------------------------------------------------------- */
    @Test
    public void addAppenderAcceptsOnlyOneAppender() {
        ListAppender secondAppender = new ListAppender();
        secondAppender.setName("SECOND");

        asyncAppender.addAppender(listAppender);
        asyncAppender.addAppender(secondAppender); // should be ignored

        Iterator<Appender<String>> it = asyncAppender.iteratorForAppenders();
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals("Only one appender should be attached", 1, count);
        assertEquals("Attached appender should be the first one added",
                "LIST", asyncAppender.getAppender("LIST").getName());
    }

    /** --------------------------------------------------------------------
     *  7.  detachAppender by reference and by name.
     * -------------------------------------------------------------------- */
    @Test
    public void detachAppenderWorksByReferenceAndName() {
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();

        assertTrue(asyncAppender.isAttached(listAppender));

        // Detach by reference
        boolean removedByRef = asyncAppender.detachAppender(listAppender);
        assertTrue("detachAppender(Appender) should return true", removedByRef);
        assertFalse(asyncAppender.isAttached(listAppender));

        // Re‑attach for name‑based test
        asyncAppender.addAppender(listAppender);
        assertTrue(asyncAppender.isAttached(listAppender));

        // Detach by name
        boolean removedByName = asyncAppender.detachAppender("LIST");
        assertTrue("detachAppender(String) should return true", removedByName);
        assertFalse(asyncAppender.isAttached(listAppender));
    }

    /** --------------------------------------------------------------------
     *  8.  Worker flushes remaining events on stop().
     * -------------------------------------------------------------------- */
    @Test
    public void workerFlushesAllQueuedEventsOnStop() throws InterruptedException {
        asyncAppender.addAppender(listAppender);
        asyncAppender.setQueueSize(5);
        asyncAppender.start();

        // Queue three events, but let the worker be slower by sleeping inside the appender.
        ListAppender slowAppender = new ListAppender() {
            @Override public void doAppend(String event) {
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
                super.doAppend(event);
            }
        };
        slowAppender.setName("SLOW");
        asyncAppender.detachAndStopAllAppenders(); // clear any previous appender
        asyncAppender.addAppender(slowAppender);
        asyncAppender.start();

        asyncAppender.append("e1");
        asyncAppender.append("e2");
        asyncAppender.append("e3");

        // Immediately stop – the worker should flush the three events before exiting.
        asyncAppender.stop();

        // Give a little time for the flush loop to finish.
        TimeUnit.MILLISECONDS.sleep(500);

        List<String> received = slowAppender.getEvents();
        assertEquals("All queued events must be flushed on stop()", 3, received.size());
        assertTrue(received.contains("e1"));
        assertTrue(received.contains("e2"));
        assertTrue(received.contains("e3"));
    }

    /** --------------------------------------------------------------------
     *  9.  setNeverBlock / isNeverBlock round‑trip.
     * -------------------------------------------------------------------- */
    @Test
    public void neverBlockGetterSetter() {
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock());

        asyncAppender.setNeverBlock(false);
        assertFalse(asyncAppender.isNeverBlock());
    }

    /** --------------------------------------------------------------------
     * 10.  getNumberOfElementsInQueue reflects the actual queue size.
     * -------------------------------------------------------------------- */
    @Test
    public void numberOfElementsInQueueMatchesQueuedEvents() {
        asyncAppender.addAppender(listAppender);
        asyncAppender.setQueueSize(4);
        asyncAppender.start();

        asyncAppender.append("x");
        asyncAppender.append("y");
        assertEquals(2, asyncAppender.getNumberOfElementsInQueue());

        // Let the worker consume one event.
        waitForWorkerToDrain();

        // After processing, the queue should be empty (or contain the leftover if any).
        assertTrue(asyncAppender.getNumberOfElementsInQueue() <= 1);
    }

    /** --------------------------------------------------------------------
     * Helper: wait a short period for the worker thread to process the queue.
     * -------------------------------------------------------------------- */
    private void waitForWorkerToDrain() {
        try {
            // The worker sleeps only when the queue is empty; a short wait is enough.
            TimeUnit.MILLISECONDS.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
