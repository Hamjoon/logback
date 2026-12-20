package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import ch.qos.logback.core.Context;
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
 * The suite covers:
 * <ul>
 *   <li>Normal start/stop lifecycle.</li>
 *   <li>Configuration edge cases (invalid queue size, missing appender, etc.).</li>
 *   <li>Queue‑related behaviour (remaining capacity, discarding threshold, never‑block mode).</li>
 *   <li>Appender management (add, detach, iterator).</li>
 *   <li>Discardable‑event handling via a subclass that overrides {@code isDiscardable}.</li>
 * </ul>
 *
 * No external mocking framework is used – all collaborators are real concrete
 * implementations defined inside this test class.
 */
public class AsyncAppenderBaseTest {

    private static final String TEST_APPENDER_NAME = "TEST";

    private AsyncAppenderBase<String> asyncAppender;
    private RecordingAppender recordingAppender;

    /** Simple {@link Appender} implementation that records every event it receives. */
    private static class RecordingAppender extends UnsynchronizedAppenderBase<String> {
        private final List<String> events = new ArrayList<>();
        private boolean started = false;

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }

        @Override
        public void start() {
            super.start();
            started = true;
        }

        @Override
        public void stop() {
            super.stop();
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        public List<String> getEvents() {
            return events;
        }
    }

    /** Subclass of {@link AsyncAppenderBase} that treats a specific string as discardable. */
    private static class DiscardableAsyncAppender extends AsyncAppenderBase<String> {
        private final String discardableMarker;

        DiscardableAsyncAppender(String discardableMarker) {
            this.discardableMarker = discardableMarker;
        }

        @Override
        protected boolean isDiscardable(String eventObject) {
            return discardableMarker.equals(eventObject);
        }
    }

    /** Minimal {@link Context} implementation – all methods are no‑ops. */
    private static class SimpleContext implements Context {
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    @Before
    public void setUp() {
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(new SimpleContext());

        recordingAppender = new RecordingAppender();
        recordingAppender.setName(TEST_APPENDER_NAME);
        recordingAppender.setContext(new SimpleContext());
        recordingAppender.start();
    }

    @After
    public void tearDown() {
        // Ensure the async appender is stopped even if a test fails.
        asyncAppender.stop();
        recordingAppender.stop();
    }

    /* --------------------------------------------------------------------- */
    /*  Public method list (extracted from the source)                      */
    /* --------------------------------------------------------------------- */
    // start()
    // stop()
    // isQueueBelowDiscardingThreshold()
    // getQueueSize()
    // setQueueSize(int)
    // getDiscardingThreshold()
    // setDiscardingThreshold(int)
    // getMaxFlushTime()
    // setMaxFlushTime(int)
    // getNumberOfElementsInQueue()
    // setNeverBlock(boolean)
    // isNeverBlock()
    // getRemainingCapacity()
    // addAppender(Appender<E>)
    // iteratorForAppenders()
    // getAppender(String)
    // isAttached(Appender<E>)
    // detachAndStopAllAppenders()
    // detachAppender(Appender<E>)
    // detachAppender(String)

    /* --------------------------------------------------------------------- */
    /*  Basic lifecycle tests                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartCreatesQueueAndStartsWorker() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        assertTrue("AsyncAppender should be started", asyncAppender.isStarted());
        assertEquals("Remaining capacity must equal configured queue size",
                asyncAppender.getQueueSize(), asyncAppender.getRemainingCapacity());

        // Worker thread should be alive (daemon)
        Thread worker = getWorkerThread(asyncAppender);
        assertNotNull("Worker thread should exist after start()", worker);
        assertTrue("Worker thread must be alive", worker.isAlive());
    }

    @Test
    public void testStartFailsWhenNoAppenderAttached() {
        asyncAppender.start();
        assertFalse("AsyncAppender must not start without an attached appender", asyncAppender.isStarted());
    }

    @Test
    public void testStartFailsWhenQueueSizeIsInvalid() {
        asyncAppender.setQueueSize(0); // invalid
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();
        assertFalse("AsyncAppender must not start with queueSize < 1", asyncAppender.isStarted());
    }

    @Test
    public void testStopJoinsWorkerAndFlushesQueue() throws Exception {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        // Append a few events
        asyncAppender.doAppend("msg1");
        asyncAppender.doAppend("msg2");

        // Give the worker a moment to process the two events
        TimeUnit.MILLISECONDS.sleep(200);

        asyncAppender.stop();

        // After stop the worker must have terminated
        Thread worker = getWorkerThread(asyncAppender);
        assertNotNull(worker);
        assertFalse("Worker thread must have terminated after stop()", worker.isAlive());

        // All events must have been delivered to the attached appender
        List<String> received = recordingAppender.getEvents();
        assertTrue(received.contains("msg1"));
        assertTrue(received.contains("msg2"));
    }

    /* --------------------------------------------------------------------- */
    /*  Queue‑related behaviour                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRemainingCapacityReflectsQueueUsage() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.setQueueSize(4);
        asyncAppender.start();

        assertEquals(4, asyncAppender.getRemainingCapacity());

        asyncAppender.doAppend("a");
        asyncAppender.doAppend("b");

        // Two items queued, two slots still free
        assertEquals(2, asyncAppender.getRemainingCapacity());
    }

    @Test
    public void testIsQueueBelowDiscardingThreshold() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.setQueueSize(10);
        asyncAppender.start();

        // Default discardingThreshold = queueSize/5 = 2
        // Fill the queue with 9 items – remaining capacity = 1 (< 2)
        for (int i = 0; i < 9; i++) {
            asyncAppender.doAppend("msg-" + i);
        }

        // Allow worker to consume a few items so that queue stays full
        // (worker runs concurrently, but we intentionally keep it busy)
        assertTrue(asyncAppender.isQueueBelowDiscardingThreshold());
    }

    @Test
    public void testNeverBlockModeOffersInsteadOfPut() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.setQueueSize(2);
        asyncAppender.setNeverBlock(true);
        asyncAppender.start();

        asyncAppender.doAppend("first");
        asyncAppender.doAppend("second");
        // Queue is now full; with neverBlock=true the third offer should be dropped silently
        asyncAppender.doAppend("third");

        // The third message must not be present in the attached appender
        // (worker may have already processed the first two, so we wait)
        TimeUnit.MILLISECONDS.sleep(200);
        List<String> received = recordingAppender.getEvents();

        assertTrue(received.contains("first"));
        assertTrue(received.contains("second"));
        assertFalse("Message should be dropped when neverBlock is true and queue is full", received.contains("third"));
    }

    @Test
    public void testDiscardableEventIsSkippedWhenQueueIsFull() throws Exception {
        // Create an async appender that treats the string "DISCARD" as discardable
        DiscardableAsyncAppender discardableAsync = new DiscardableAsyncAppender("DISCARD");
        discardableAsync.setContext(new SimpleContext());

        // Very small queue to reach the threshold quickly
        discardableAsync.setQueueSize(3);
        discardableAsync.addAppender(recordingAppender);
        discardableAsync.start();

        // Fill the queue so that remaining capacity < discardingThreshold (default 0)
        discardableAsync.doAppend("msg1");
        discardableAsync.doAppend("msg2");

        // At this point the queue is full; the next event is discardable
        discardableAsync.doAppend("DISCARD");

        // Give worker a moment
        TimeUnit.MILLISECONDS.sleep(200);
        discardableAsync.stop();

        List<String> received = recordingAppender.getEvents();
        assertTrue(received.contains("msg1"));
        assertTrue(received.contains("msg2"));
        assertFalse("Discardable event must be ignored when queue is below threshold", received.contains("DISCARD"));
    }

    /* --------------------------------------------------------------------- */
    /*  Appender management tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAppenderAllowsOnlyOne() {
        Appender<String> secondAppender = new RecordingAppender();
        secondAppender.setName("SECOND");

        asyncAppender.addAppender(recordingAppender);
        asyncAppender.addAppender(secondAppender); // should be ignored

        Iterator<Appender<String>> it = asyncAppender.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals(TEST_APPENDER_NAME, it.next().getName());
        assertFalse("Only one appender should be attached", it.hasNext());
    }

    @Test
    public void testDetachAppenderByReference() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        assertTrue("Appender must be attached before detach", asyncAppender.isAttached(recordingAppender));

        boolean detached = asyncAppender.detachAppender(recordingAppender);
        assertTrue("detachAppender should return true", detached);
        assertFalse("Appender must no longer be attached", asyncAppender.isAttached(recordingAppender));
    }

    @Test
    public void testDetachAppenderByName() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        boolean detached = asyncAppender.detachAppender(TEST_APPENDER_NAME);
        assertTrue(detached);
        assertFalse(asyncAppender.isAttached(recordingAppender));
    }

    @Test
    public void testGetAppenderByName() {
        asyncAppender.addAppender(recordingAppender);
        Appender<String> retrieved = asyncAppender.getAppender(TEST_APPENDER_NAME);
        assertSame("getAppender should return the previously added appender", recordingAppender, retrieved);
    }

    @Test
    public void testDetachAndStopAllAppenders() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        asyncAppender.detachAndStopAllAppenders();
        assertFalse("Appender must be detached after detachAndStopAllAppenders()", asyncAppender.isAttached(recordingAppender));
        assertFalse("Appender must be stopped after detachAndStopAllAppenders()", recordingAppender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  Getter / Setter tests                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testQueueSizeGetterSetter() {
        asyncAppender.setQueueSize(123);
        assertEquals(123, asyncAppender.getQueueSize());
    }

    @Test
    public void testDiscardingThresholdGetterSetter() {
        asyncAppender.setDiscardingThreshold(42);
        assertEquals(42, asyncAppender.getDiscardingThreshold());
    }

    @Test
    public void testMaxFlushTimeGetterSetter() {
        asyncAppender.setMaxFlushTime(5555);
        assertEquals(5555, asyncAppender.getMaxFlushTime());
    }

    @Test
    public void testNeverBlockGetterSetter() {
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock());
        asyncAppender.setNeverBlock(false);
        assertFalse(asyncAppender.isNeverBlock());
    }

    @Test
    public void testNumberOfElementsInQueue() throws Exception {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.setQueueSize(5);
        asyncAppender.start();

        asyncAppender.doAppend("one");
        asyncAppender.doAppend("two");

        // Queue may have already been drained by the worker; we wait a bit
        TimeUnit.MILLISECONDS.sleep(100);
        int size = asyncAppender.getNumberOfElementsInQueue();
        // Size can be 0 (if worker processed quickly) or 2 (if not yet processed)
        assertTrue("Size must be between 0 and 2", size >= 0 && size <= 2);
    }

    /* --------------------------------------------------------------------- */
    /*  Helper utilities                                                     */
    /* --------------------------------------------------------------------- */

    /**
     * Retrieves the private {@code worker} thread instance via reflection.
     * This is required only for assertions about the thread's liveness.
     */
    private static Thread getWorkerThread(AsyncAppenderBase<?> appender) {
        try {
            java.lang.reflect.Field f = AsyncAppenderBase.class.getDeclaredField("worker");
            f.setAccessible(true);
            return (Thread) f.get(appender);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
