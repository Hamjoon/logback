package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Comprehensive unit tests for {@link AsyncAppenderBase}.
 *
 * The tests are written in the same package as the class under test
 * so that package‑private members (e.g. the {@code worker} thread) can be
 * accessed directly.
 */
public class AsyncAppenderBaseTest {

    /**
     * Minimal {@link Appender} implementation that records received events
     * and optionally counts down a {@link CountDownLatch} so that tests can
     * wait for asynchronous processing to finish.
     */
    private static class TestAppender implements Appender<String> {
        private String name;
        private final List<String> events = new ArrayList<>();
        private final CountDownLatch latch;
        private Context context;

        TestAppender(String name, int expectedEvents) {
            this.name = name;
            this.latch = new CountDownLatch(expectedEvents);
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public void doAppend(String event) {
            events.add(event);
            latch.countDown();
        }

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        @Override public void addFilter(Filter<String> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public List<Filter<String>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
        @Override public FilterReply getFilterChainDecision(String event) { return FilterReply.NEUTRAL; }

        List<String> getEvents() {
            return events;
        }

        boolean await(long timeout, TimeUnit unit) throws InterruptedException {
            return latch.await(timeout, unit);
        }
    }

    /**
     * Subclass of {@link AsyncAppenderBase} that marks any event whose
     * string starts with {@code "discard"} as discardable.
     */
    private static class DiscardableAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected boolean isDiscardable(String eventObject) {
            return eventObject != null && eventObject.startsWith("discard");
        }
    }

    /**
     * Simple {@link Context} stub – the tests do not need any real context
     * functionality, they only need a non‑null reference for the constructor of
     * {@link InterruptUtil}.
     */
    private static class SimpleContext implements Context {
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public void reset() {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public void register(Object o) {}
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        @Override public String getProperty(String key, String defaultValue) { return defaultValue; }
    }

    /* --------------------------------------------------------------------- */
    /* Basic lifecycle tests                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenNoAppenderAttached() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new SimpleContext());

        // No appender attached – start should refuse to start.
        async.start();
        assertFalse("Appender should not be started when no child appender is attached", async.isStarted());
    }

    @Test
    public void testStartInitialisesQueueAndWorker() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new SimpleContext());

        TestAppender appender = new TestAppender("test", 0);
        async.addAppender(appender);
        async.setQueueSize(16);
        async.start();

        assertTrue("AsyncAppenderBase should be started", async.isStarted());
        assertNotNull("Blocking queue must be initialised", async.blockingQueue);
        assertEquals("Queue size must match the configured value", 16, async.getQueueSize());

        // discardingThreshold defaults to queueSize/5
        assertEquals(3, async.getDiscardingThreshold());

        // worker thread must be a daemon and correctly named
        Thread worker = async.worker;
        assertTrue("Worker thread must be a daemon", worker.isDaemon());
        assertTrue("Worker thread name must contain the appender name",
                worker.getName().contains("AsyncAppender-Worker-" + async.getName()));
        assertTrue("Worker thread must be alive after start", worker.isAlive());

        // clean up
        async.stop();
        assertFalse("Worker thread should terminate after stop", worker.isAlive());
    }

    @Test
    public void testStopFlushesRemainingEvents() throws InterruptedException {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new SimpleContext());

        // Expect 3 events to be processed before stop completes.
        TestAppender appender = new TestAppender("test", 3);
        async.addAppender(appender);
        async.setQueueSize(10);
        async.start();

        async.doAppend("msg1");
        async.doAppend("msg2");
        async.doAppend("msg3");

        // Stop should wait for the worker to flush the three events.
        async.stop();

        // Verify that all three messages have been received.
        assertEquals(Arrays.asList("msg1", "msg2", "msg3"), appender.getEvents());
    }

    /* --------------------------------------------------------------------- */
    /* Queue behaviour tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNeverBlockDropsWhenQueueFull() throws InterruptedException {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new SimpleContext());

        // Queue size 2, neverBlock = true
        async.setQueueSize(2);
        async.setNeverBlock(true);
        TestAppender appender = new TestAppender("test", 2); // we only expect 2 messages
        async.addAppender(appender);
        async.start();

        async.doAppend("msg1");
        async.doAppend("msg2");
        // Queue is now full; the following message will be silently dropped.
        async.doAppend("msg3");

        // Allow worker to process what it can.
        async.stop();

        // Only the first two messages should have been delivered.
        assertEquals(Arrays.asList("msg1", "msg2"), appender.getEvents());
    }

    @Test
    public void testPutUninterruptiblyRestoresInterruptedFlag() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new SimpleContext());

        TestAppender appender = new TestAppender("test", 1);
        async.addAppender(appender);
        async.setQueueSize(5);
        async.start();

        // Ensure the current thread is interrupted before calling append.
        Thread.currentThread().interrupt();
        async.doAppend("msg");

        // The implementation re‑sets the interrupt flag after handling the
        // InterruptedException internally.
        assertTrue("Thread interrupt status must be true after putUninterruptibly",
                Thread.currentThread().isInterrupted());

        // Clean up – clear interrupt flag for the remainder of the test suite.
        Thread.interrupted();

        async.stop();
    }

    @Test
    public void testDiscardableEventIsIgnoredWhenQueueNearFull() throws InterruptedException {
        // Queue size 5 → default discardingThreshold = 1
        DiscardableAsyncAppender async = new DiscardableAsyncAppender();
        async.setContext(new SimpleContext());
        async.setQueueSize(5);
        // We will enqueue 4 normal events, leaving remainingCapacity = 1 (< threshold)
        TestAppender appender = new TestAppender("test", 4);
        async.addAppender(appender);
        async.start();

        // Fill the queue with non‑discardable events.
        async.doAppend("msg1");
        async.doAppend("msg2");
        async.doAppend("msg3");
        async.doAppend("msg4");

        // At this point remaining capacity = 1 (threshold = 1) → below threshold.
        // The next discardable event must be ignored.
        async.doAppend("discard-me");

        // Stop and wait for processing.
        async.stop();

        // Only the four non‑discardable messages should be present.
        assertEquals(Arrays.asList("msg1", "msg2", "msg3", "msg4"), appender.getEvents());
    }

    @Test
    public void testGetRemainingCapacityReflectsQueueState() throws InterruptedException {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new SimpleContext());
        async.setQueueSize(3);
        TestAppender appender = new TestAppender("test", 2);
        async.addAppender(appender);
        async.start();

        assertEquals(3, async.getRemainingCapacity());

        async.doAppend("a");
        assertEquals(2, async.getRemainingCapacity());

        async.doAppend("b");
        assertEquals(1, async.getRemainingCapacity());

        async.stop();
    }

    /* --------------------------------------------------------------------- */
    /* Getter / Setter validation                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSettersAndGettersWork() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();

        async.setQueueSize(42);
        assertEquals(42, async.getQueueSize());

        async.setDiscardingThreshold(7);
        assertEquals(7, async.getDiscardingThreshold());

        async.setMaxFlushTime(1234);
        assertEquals(1234, async.getMaxFlushTime());

        async.setNeverBlock(true);
        assertTrue(async.isNeverBlock());

        async.setNeverBlock(false);
        assertFalse(async.isNeverBlock());
    }

    /* --------------------------------------------------------------------- */
    /* Appender attachment edge cases                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddingSecondAppenderIsIgnored() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new SimpleContext());

        TestAppender first = new TestAppender("first", 0);
        TestAppender second = new TestAppender("second", 0);

        async.addAppender(first);
        // Attempt to add a second appender – should be ignored.
        async.addAppender(second);

        // Only the first appender should be attached.
        Iterator<Appender<String>> it = async.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals("first", it.next().getName());
        assertFalse(it.hasNext());
    }

    @Test
    public void testDetachAndStopAllAppenders() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new SimpleContext());

        TestAppender appender = new TestAppender("test", 0);
        async.addAppender(appender);
        async.start();

        // The detachAndStopAllAppenders call is exercised indirectly by stop(),
        // but we also invoke it directly to ensure it does not throw.
        async.detachAndStopAllAppenders();

        // After detaching, iterator should be empty.
        assertFalse(async.iteratorForAppenders().hasNext());

        async.stop();
    }
}
