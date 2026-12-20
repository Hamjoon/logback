package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class AsyncAppenderBaseTest {

    /** Simple in‑memory appender that records received events. */
    private static class RecordingAppender implements Appender<String> {
        private final String name;
        private final List<String> events = new ArrayList<>();
        private boolean started = false;
        private Context context;

        RecordingAppender(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
        @Override public void doAppend(String eventObject) throws LogbackException {
            events.add(eventObject);
        }
        @Override public void addFilter(Filter<String> newFilter) { /* no‑op */ }
        @Override public void clearAllFilters() { /* no‑op */ }
        @Override public List<Filter<String>> getCopyOfAttachedFiltersList() { return new ArrayList<>(); }
        @Override public FilterReply getFilterChainDecision(String event) { return FilterReply.NEUTRAL; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        List<String> getEvents() { return events; }
    }

    /** AsyncAppender that makes isDiscardable() configurable for tests. */
    private static class TestableAsyncAppender extends AsyncAppenderBase<String> {
        private boolean discardable = false;

        void setDiscardable(boolean discardable) {
            this.discardable = discardable;
        }

        @Override
        protected boolean isDiscardable(String eventObject) {
            return discardable;
        }

        @Override
        protected void preprocess(String eventObject) {
            // No preprocessing needed for tests.
        }
    }

    private ContextBase context;
    private RecordingAppender appender;
    private TestableAsyncAppender async;

    @Before
    public void setUp() {
        context = new ContextBase();
        appender = new RecordingAppender("REC");
        appender.setContext(context);
        appender.start();

        async = new TestableAsyncAppender();
        async.setContext(context);
    }

    @After
    public void tearDown() {
        // Ensure the async appender is stopped after each test to avoid stray threads.
        async.stop();
    }

    /** Helper to retrieve a private field via reflection. */
    private static <T> T getPrivateField(Object target, String name, Class<T> type) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return type.cast(f.get(target));
    }

    /** Verify that start() fails when no appender is attached. */
    @Test
    public void testStartWithoutAppender() throws Exception {
        async.start();
        assertFalse("AsyncAppender should not be started without an attached appender", async.isStarted());

        // The worker thread should not have been started.
        Thread worker = getPrivateField(async, "worker", Thread.class);
        assertFalse("Worker thread must not be alive", worker.isAlive());

        // Verify that an error status was added.
        StatusManager sm = context.getStatusManager();
        boolean found = sm.getCopyOfStatusList().stream()
                .anyMatch(st -> st.getLevel() == Status.ERROR && st.getMessage().contains("No attached appenders"));
        assertTrue("Expected error about missing appender", found);
    }

    /** Normal start with a single attached appender. */
    @Test
    public void testStartWithAppender() throws Exception {
        async.addAppender(appender);
        async.start();

        assertTrue("AsyncAppender should be started", async.isStarted());

        Thread worker = getPrivateField(async, "worker", Thread.class);
        assertTrue("Worker thread must be alive after start", worker.isAlive());

        // discardingThreshold defaults to queueSize/5
        assertEquals("Discarding threshold should be queueSize/5", AsyncAppenderBase.DEFAULT_QUEUE_SIZE / 5,
                async.getDiscardingThreshold());
    }

    /** Start fails when queueSize is set to an illegal value. */
    @Test
    public void testStartWithInvalidQueueSize() {
        async.setQueueSize(0);
        async.addAppender(appender);
        async.start();

        assertFalse("AsyncAppender must not start with invalid queueSize", async.isStarted());

        boolean found = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(st -> st.getLevel() == Status.ERROR && st.getMessage().contains("Invalid queue size"));
        assertTrue("Expected error about invalid queue size", found);
    }

    /** Verify that only a single appender may be attached. */
    @Test
    public void testAddAppenderOnlyOneAllowed() {
        RecordingAppender second = new RecordingAppender("SECOND");
        second.setContext(context);
        second.start();

        async.addAppender(appender);
        async.addAppender(second); // should be ignored with a warning

        Iterator<Appender<String>> it = async.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals("REC", it.next().getName());
        assertFalse(it.hasNext());

        // warning about duplicate appender
        boolean warnFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(st -> st.getLevel() == Status.WARN && st.getMessage().contains("One and only one appender"));
        assertTrue("Expected warning about duplicate appender", warnFound);
    }

    /** Test discard logic when queue is below discarding threshold. */
    @Test
    public void testDiscardWhenBelowThreshold() throws Exception {
        async.setQueueSize(5);
        async.setDiscardingThreshold(2); // discard when remainingCapacity < 2
        async.setNeverBlock(true); // use non‑blocking offer()
        async.addAppender(appender);
        async.start();

        // Fill the queue with 4 items -> remaining capacity = 1 (<2)
        async.append("A1");
        async.append("A2");
        async.append("A3");
        async.append("A4");

        // Make events discardable
        async.setDiscardable(true);
        async.append("DISCARD_ME"); // should be silently dropped

        // Queue size should remain 4
        assertEquals(4, async.getNumberOfElementsInQueue());

        // The discarded event must never reach the underlying appender.
        async.stop(); // flush remaining events
        List<String> recorded = appender.getEvents();
        assertFalse("Discarded event must not be recorded", recorded.contains("DISCARD_ME"));
        assertEquals(4, recorded.size());
    }

    /** When neverBlock is true, events are offered and may be dropped when queue is full. */
    @Test
    public void testNeverBlockDropsOnFullQueue() throws Exception {
        async.setQueueSize(2);
        async.setNeverBlock(true);
        async.addAppender(appender);
        async.start();

        async.append("first");
        async.append("second"); // queue now full
        async.append("third");  // should be dropped

        assertEquals(2, async.getNumberOfElementsInQueue());

        async.stop();
        List<String> rec = appender.getEvents();
        assertEquals(2, rec.size());
        assertTrue(rec.contains("first"));
        assertTrue(rec.contains("second"));
        assertFalse(rec.contains("third"));
    }

    /** putUninterruptibly should retry after an interruption. */
    @Test
    public void testPutUninterruptiblyHandlesInterrupt() throws Exception {
        async.setQueueSize(1);
        async.setNeverBlock(false); // use blocking put
        async.addAppender(appender);
        async.start();

        // Fill the queue so the next put will block.
        async.append("blocked");

        // In another thread, attempt to put a second element and interrupt it.
        Thread t = new Thread(() -> async.append("second"));
        t.start();

        // Give the thread a moment to block on the queue.
        Thread.sleep(100);
        t.interrupt(); // cause InterruptedException inside putUninterruptibly

        // Now make space in the queue so the blocked thread can finish.
        async.stop(); // this will flush the queue and allow the blocked put to succeed

        t.join(1000);
        // After stop, the worker has processed everything, so both events should be recorded.
        List<String> rec = appender.getEvents();
        assertTrue(rec.contains("blocked"));
        assertTrue(rec.contains("second"));
    }

    /** Verify remaining capacity and size queries. */
    @Test
    public void testQueueSizeAndRemainingCapacity() {
        async.setQueueSize(3);
        async.addAppender(appender);
        async.start();

        assertEquals(0, async.getNumberOfElementsInQueue());
        assertEquals(3, async.getRemainingCapacity());

        async.append("e1");
        async.append("e2");

        assertEquals(2, async.getNumberOfElementsInQueue());
        assertEquals(1, async.getRemainingCapacity());
    }

    /** Ensure that stop respects maxFlushTime and logs a warning if the worker does not finish. */
    @Test
    public void testStopWithTimeoutWarning() throws Exception {
        // Use a very small maxFlushTime to force a timeout.
        async.setMaxFlushTime(1);
        async.setQueueSize(2);
        async.addAppender(appender);
        async.start();

        // Fill the queue; the worker will be busy processing them.
        async.append("x1");
        async.append("x2");

        // Immediately stop – the worker may not finish within 1 ms.
        async.stop();

        // Verify that a WARN status about timeout was added.
        boolean warnFound = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(st -> st.getLevel() == Status.WARN && st.getMessage().contains("Max queue flush timeout"));
        assertTrue("Expected warning about max flush timeout", warnFound);
    }

    /** Verify that detachAppender(String) removes the attached appender. */
    @Test
    public void testDetachAppenderByName() {
        async.addAppender(appender);
        assertTrue(async.isAttached(appender));
        assertTrue(async.detachAppender("REC"));
        assertFalse(async.isAttached(appender));
    }

    /** Verify that detachAndStopAllAppenders stops the underlying appender. */
    @Test
    public void testDetachAndStopAllAppenders() {
        async.addAppender(appender);
        async.start();
        async.stop(); // stop triggers detachAndStopAllAppenders inside Worker
        assertFalse("Underlying appender must be stopped", appender.isStarted());
    }

    /** Worker thread processes events and flushes them on stop. */
    @Test
    public void testWorkerProcessesAndFlushesEvents() throws Exception {
        async.setQueueSize(10);
        async.addAppender(appender);
        async.start();

        async.append("msg1");
        async.append("msg2");

        // Give the worker a chance to process.
        Thread.sleep(200);
        List<String> rec1 = appender.getEvents();
        assertTrue(rec1.contains("msg1"));
        assertTrue(rec1.contains("msg2"));

        // Append more events after some processing, then stop.
        async.append("msg3");
        async.append("msg4");
        async.stop(); // should flush remaining events

        List<String> rec2 = appender.getEvents();
        assertTrue(rec2.contains("msg3"));
        assertTrue(rec2.contains("msg4"));
    }

    /** Verify getter/setter pairs work as expected. */
    @Test
    public void testGetterSetterPairs() {
        async.setQueueSize(123);
        assertEquals(123, async.getQueueSize());

        async.setDiscardingThreshold(45);
        assertEquals(45, async.getDiscardingThreshold());

        async.setMaxFlushTime(777);
        assertEquals(777, async.getMaxFlushTime());

        async.setNeverBlock(true);
        assertTrue(async.isNeverBlock());

        async.setNeverBlock(false);
        assertFalse(async.isNeverBlock());
    }
}
