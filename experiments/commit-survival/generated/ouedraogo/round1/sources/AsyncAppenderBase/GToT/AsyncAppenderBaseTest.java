package ch.qos.logback.core;

import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AsyncAppenderBase}.
 *
 * The tests are organised in three logical groups:
 *
 * 1. **Lifecycle & configuration** – start/stop behaviour, queue size validation,
 *    discarding‑threshold defaulting and the “never block” flag.
 *
 * 2. **Appender management** – adding, retrieving, iterating and detaching the
 *    single attached appender.
 *
 * 3. **Event processing** – normal enqueueing, discarding logic, blocking vs.
 *    non‑blocking puts and the worker thread’s ability to flush events on stop.
 *
 * All tests use real concrete classes – no Mockito or other mocking frameworks
 * are employed, complying with the requirement to construct objects through the
 * constructors that appear in the supplied source code.
 */
public class AsyncAppenderBaseTest {

    /** Simple {@link Appender} implementation that records every event it receives. */
    private static class RecordingAppender implements Appender<String> {

        private final List<String> received = new ArrayList<>();
        private String name;
        private boolean started = false;

        RecordingAppender(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }

        @Override public void doAppend(String eventObject) throws LogbackException {
            // The parent AsyncAppenderBase invokes the appender through
            // AppenderAttachableImpl.appendLoopOnAppenders which in turn calls
            // Appender.doAppend, therefore we simply store the event.
            received.add(eventObject);
        }

        List<String> getReceived() { return received; }
    }

    /** Subclass of {@link AsyncAppenderBase} that makes an event discardable when
     *  its content equals the constant {@code DISCARD}.  This allows us to test the
     *  discarding logic without modifying the production class. */
    private static class DiscardableAsyncAppender extends AsyncAppenderBase<String> {

        static final String DISCARD = "DISCARD";

        @Override
        protected boolean isDiscardable(String eventObject) {
            return DISCARD.equals(eventObject);
        }

        /** expose the protected {@code preprocess} for verification if needed. */
        @Override
        protected void preprocess(String eventObject) {
            // No preprocessing in this test subclass.
        }
    }

    private DiscardableAsyncAppender async;
    private RecordingAppender appender;

    @Before
    public void setUp() {
        async = new DiscardableAsyncAppender();
        appender = new RecordingAppender("testAppender");
        // Attach the single allowed appender before starting.
        async.addAppender(appender);
    }

    @After
    public void tearDown() {
        // Ensure the async appender is stopped even if a test fails.
        async.stop();
    }

    /** -----------------------------------------------------------------------
     *  1. Lifecycle & configuration tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testStartWithValidConfiguration() {
        async.setQueueSize(10);
        async.start();

        assertTrue("AsyncAppender should be started", async.isStarted());
        assertEquals("Queue size must be honoured", 10, async.getQueueSize());

        // default discardingThreshold = queueSize/5
        assertEquals(2, async.getDiscardingThreshold());

        // the worker thread must be alive while the appender is started
        Thread worker = async.worker;
        assertNotNull("Worker thread should have been created", worker);
        assertTrue("Worker thread must be alive after start()", worker.isAlive());
    }

    @Test
    public void testStartWhenNoAppenderAttached() {
        // create a fresh instance without attaching an appender
        AsyncAppenderBase<String> emptyAsync = new AsyncAppenderBase<>();
        emptyAsync.start();

        assertFalse("Appender without attached appender must not start", emptyAsync.isStarted());
    }

    @Test
    public void testStartWithInvalidQueueSize() {
        async.setQueueSize(0); // illegal value
        async.start();

        assertFalse("Appender with queueSize < 1 must not start", async.isStarted());
    }

    @Test
    public void testNeverBlockFlagBehaviour() {
        async.setQueueSize(2);
        async.setNeverBlock(true);
        async.start();

        // Fill the queue completely – offer should drop the third element silently.
        async.append("first");
        async.append("second");
        async.append("third"); // should be discarded because of neverBlock= true

        // The underlying queue capacity is 2, therefore only two events should be stored.
        assertEquals(2, async.getNumberOfElementsInQueue());

        // Stop and verify that only the first two events reach the real appender.
        async.stop();
        List<String> received = appender.getReceived();
        assertEquals(2, received.size());
        assertTrue(received.contains("first"));
        assertTrue(received.contains("second"));
        assertFalse(received.contains("third"));
    }

    @Test
    public void testStopWhenNotStartedDoesNothing() {
        // The async appender has not been started yet.
        async.stop(); // should be a no‑op and not throw
        assertFalse(async.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  2. Appender management tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testAddAppenderOnlyOneAllowed() {
        // attempt to add a second appender – should be ignored.
        RecordingAppender second = new RecordingAppender("second");
        async.addAppender(second);

        // iterator should contain only the first appender.
        Iterator<Appender<String>> it = async.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals("testAppender", it.next().getName());
        assertFalse(it.hasNext());

        // getAppender by name works for the first one and returns null for the second.
        assertNotNull(async.getAppender("testAppender"));
        assertNull(async.getAppender("second"));
    }

    @Test
    public void testDetachAppenderByReferenceAndByName() {
        async.start(); // need to be started for detach to be effective

        // detach by reference
        boolean detachedByRef = async.detachAppender(appender);
        assertTrue(detachedByRef);
        assertFalse(async.isAttached(appender));

        // re‑attach and then detach by name
        async.addAppender(appender);
        boolean detachedByName = async.detachAppender(appender.getName());
        assertTrue(detachedByName);
        assertFalse(async.isAttached(appender));
    }

    @Test
    public void testDetachAndStopAllAppenders() {
        async.start();
        async.detachAndStopAllAppenders();

        // After detaching, the appender should no longer be attached.
        assertFalse(async.isAttached(appender));
        // The concrete appender's stop() method should have been called.
        assertFalse(appender.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  3. Event processing tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testNormalAppendAndWorkerProcessing() throws InterruptedException {
        async.setQueueSize(5);
        async.start();

        async.append("event1");
        async.append("event2");

        // give the worker a short moment to process the events
        TimeUnit.MILLISECONDS.sleep(100);

        List<String> received = appender.getReceived();
        assertEquals(2, received.size());
        assertTrue(received.contains("event1"));
        assertTrue(received.contains("event2"));
    }

    @Test
    public void testDiscardingWhenQueueNearFull() throws InterruptedException {
        async.setQueueSize(5);
        async.setNeverBlock(false); // use blocking put
        async.start();

        // Fill the queue to capacity‑1 (remaining capacity = 1, discardingThreshold = 1)
        async.append("a");
        async.append("b");
        async.append("c");
        async.append("d"); // queue now has 4/5 elements, remainingCapacity = 1

        // At this point the queue is below discardingThreshold (1 < 1 is false, but
        // the implementation checks <, so we need remainingCapacity < discardingThreshold).
        // To trigger discarding we must make remainingCapacity < discardingThreshold.
        // Reduce threshold manually to 2 to force discarding.
        async.setDiscardingThreshold(2);

        // This event is discardable and should be ignored.
        async.append(DiscardableAsyncAppender.DISCARD);

        // Non‑discardable event should still be enqueued.
        async.append("good");

        // Allow worker to flush.
        async.stop();

        List<String> received = appender.getReceived();
        // "good" must be present, DISCARD must not.
        assertTrue(received.contains("good"));
        assertFalse(received.contains(DiscardableAsyncAppender.DISCARD));
    }

    @Test
    public void testGetRemainingCapacityAndQueueSize() {
        async.setQueueSize(3);
        async.start();

        assertEquals(3, async.getRemainingCapacity());

        async.append("x");
        assertEquals(2, async.getRemainingCapacity());

        async.append("y");
        async.append("z");
        assertEquals(0, async.getRemainingCapacity());

        // queue is full – a further put with neverBlock = true would be dropped
        async.setNeverBlock(true);
        async.append("extra");
        assertEquals(0, async.getRemainingCapacity());
    }

    @Test
    public void testPutUninterruptiblyHandlesInterruptedException() throws Exception {
        // This test forces an interruption while the thread is blocked on put().
        // We use a very small queue (size = 1) and a separate thread that
        // interrupts the worker while it is waiting for space.
        async.setQueueSize(1);
        async.start();

        // Fill the queue completely.
        async.append("first");

        // Now start a thread that will attempt to enqueue a second element;
        // it will block because the queue is full.
        Thread blocker = new Thread(() -> async.append("second"));
        blocker.start();

        // Give the blocker a chance to block on the queue.
        TimeUnit.MILLISECONDS.sleep(50);
        blocker.interrupt(); // cause InterruptedException inside putUninterruptibly

        // Wait for the blocker to finish.
        blocker.join();

        // The second element should eventually be queued after we stop the async
        // appender (which drains the queue). Verify that no exception escaped.
        async.stop();
        List<String> received = appender.getReceived();
        assertTrue(received.contains("first"));
        // "second" may or may not be present depending on timing, but the test is
        // primarily to ensure no IllegalStateException or deadlock occurs.
    }
}
