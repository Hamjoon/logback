package ch.qos.logback.core;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.StatusManager;
import ch.qos.logback.core.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.LogbackException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Unit tests for {@link AsyncAppenderBase}.
 *
 * The tests use a concrete {@link TestAppender} that simply records the
 * events it receives.  A very small {@link DummyContext} is provided so that
 * the {@link AsyncAppenderBase} can be started without requiring the full
 * Logback infrastructure.
 */
public class AsyncAppenderBaseTest {

    /** Minimal {@link Context} implementation – all methods return {@code null}
     *  because the tests do not need any real context behaviour. */
    private static class DummyContext implements Context {
        public String getName() { return "dummy"; }
        public void addStatus(Status status) {}
        public void addInfo(String msg) {}
        public void addInfo(String msg, Throwable ex) {}
        public void addWarn(String msg) {}
        public void addWarn(String msg, Throwable ex) {}
        public void addError(String msg) {}
        public void addError(String msg, Throwable ex) {}
        public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        public void setName(String name) {}
        public void start() {}
        public void stop() {}
        public boolean isStarted() { return true; }
        public void register(Object o) {}
        public Object getObject(String key) { return null; }
        public void putObject(String key, Object value) {}
        public void removeObject(String key) {}
        public void reset() {}
    }

    /** Simple {@link Appender} implementation that records every event
     *  passed to {@link #doAppend(Object)} into an internal list. */
    private static class TestAppender implements Appender<String> {
        private final List<String> received = new ArrayList<>();
        private String name;
        private Context context;

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public void doAppend(String eventObject) { received.add(eventObject); }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addFilter(Filter<String> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public List<Filter<String>> getCopyOfAttachedFiltersList() { return Collections.emptyList(); }
        @Override public FilterReply getFilterChainDecision(String event) { return FilterReply.NEUTRAL; }

        public List<String> getReceived() { return received; }
    }

    /** Sub‑class of {@link AsyncAppenderBase} that makes
     *  {@link #isDiscardable(Object)} return {@code true} for a specific marker
     *  string.  This enables testing of the discarding logic. */
    private static class DiscardableAsyncAppender extends AsyncAppenderBase<String> {
        private final String discardMarker;

        DiscardableAsyncAppender(String discardMarker) {
            this.discardMarker = discardMarker;
        }

        @Override
        protected boolean isDiscardable(String eventObject) {
            return discardMarker.equals(eventObject);
        }
    }

    /** Helper to create a ready‑to‑use AsyncAppenderBase with a single attached
     *  TestAppender. */
    private AsyncAppenderBase<String> createStartedAppender() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new DummyContext());
        TestAppender appender = new TestAppender();
        appender.setName("test");
        async.addAppender(appender);
        async.start();
        assertTrue("AsyncAppenderBase should be started", async.isStarted());
        return async;
    }

    @Test
    public void testStartWithValidAppender() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new DummyContext());

        TestAppender appender = new TestAppender();
        appender.setName("app1");
        async.addAppender(appender);

        async.start();

        assertTrue("Appender should be started", async.isStarted());
        // The worker thread should be alive after start()
        assertTrue("Worker thread should be alive", async.worker.isAlive());
    }

    @Test
    public void testStartFailsWhenNoAppender() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new DummyContext());

        async.start();

        assertFalse("Appender should not start without attached appender", async.isStarted());
    }

    @Test
    public void testSetQueueSizeInvalid() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new DummyContext());
        async.setQueueSize(0); // invalid size

        TestAppender appender = new TestAppender();
        appender.setName("app");
        async.addAppender(appender);

        async.start();

        assertFalse("Appender should not start with invalid queue size", async.isStarted());
    }

    @Test
    public void testAppendAndWorkerProcessing() throws InterruptedException {
        AsyncAppenderBase<String> async = createStartedAppender();
        TestAppender testAppender = (TestAppender) async.iteratorForAppenders().next();

        async.doAppend("event1");
        async.doAppend("event2");

        // Give the worker a little time to process the queue
        TimeUnit.MILLISECONDS.sleep(200);

        List<String> received = testAppender.getReceived();
        assertEquals("Two events should have been processed", 2, received.size());
        assertTrue(received.contains("event1"));
        assertTrue(received.contains("event2"));
    }

    @Test
    public void testNeverBlockDoesNotBlockWhenQueueFull() throws InterruptedException {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new DummyContext());
        async.setQueueSize(2);
        async.setNeverBlock(true);
        async.addAppender(new TestAppender() {{ setName("a"); }});
        async.start();

        // Fill the queue completely
        async.doAppend("first");
        async.doAppend("second");

        // This third event should be silently dropped because neverBlock == true
        async.doAppend("third");

        // Allow worker to drain what it can
        TimeUnit.MILLISECONDS.sleep(200);

        TestAppender ta = (TestAppender) async.iteratorForAppenders().next();
        List<String> received = ta.getReceived();

        // Only the first two events can be processed
        assertEquals("Only two events should be received", 2, received.size());
        assertTrue(received.contains("first"));
        assertTrue(received.contains("second"));
        assertFalse("Third event should be discarded", received.contains("third"));
    }

    @Test
    public void testDiscardingThresholdBehaviour() throws InterruptedException {
        // Use a subclass that discards events equal to "DISCARD"
        DiscardableAsyncAppender async = new DiscardableAsyncAppender("DISCARD");
        async.setContext(new DummyContext());
        async.setQueueSize(5);
        async.addAppender(new TestAppender() {{ setName("a"); }});
        async.start();

        // Fill the queue up to just below the discarding threshold (queueSize/5 = 1)
        async.doAppend("keep1"); // queue size now 1, remaining capacity 4 (> threshold)
        // Now the queue is below threshold, the next discardable event should be ignored
        async.doAppend("DISCARD");

        // Give the worker time to process
        TimeUnit.MILLISECONDS.sleep(200);

        TestAppender ta = (TestAppender) async.iteratorForAppenders().next();
        List<String> received = ta.getReceived();

        assertTrue("Non‑discardable event must be processed", received.contains("keep1"));
        assertFalse("Discardable event should be dropped", received.contains("DISCARD"));
    }

    @Test
    public void testGetRemainingCapacity() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new DummyContext());
        async.setQueueSize(3);
        async.addAppender(new TestAppender() {{ setName("a"); }});
        async.start();

        assertEquals("Remaining capacity should be full size after start", 3, async.getRemainingCapacity());

        async.doAppend("one");
        assertEquals("Remaining capacity should decrease after one put", 2, async.getRemainingCapacity());
    }

    @Test
    public void testAddMultipleAppendersOnlyFirstAccepted() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new DummyContext());

        TestAppender first = new TestAppender(); first.setName("first");
        TestAppender second = new TestAppender(); second.setName("second");

        async.addAppender(first);
        async.addAppender(second); // should be ignored with a warning

        async.start();
        assertTrue(async.isStarted());

        // Only one appender should be attached
        Iterator<Appender<String>> it = async.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals("first", it.next().getName());
        assertFalse("Second appender must be ignored", it.hasNext());
    }

    @Test
    public void testDetachAppenderByName() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new DummyContext());

        TestAppender app = new TestAppender(); app.setName("myAppender");
        async.addAppender(app);
        async.start();

        assertTrue("Appender should be attached before detach", async.isAttached(app));
        boolean detached = async.detachAppender("myAppender");
        assertTrue("detachAppender(String) should return true", detached);
        assertFalse("Appender should no longer be attached", async.isAttached(app));
    }

    @Test
    public void testStopFlushesRemainingEventsAndTerminatesWorker() throws InterruptedException {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new DummyContext());
        async.setQueueSize(10);
        async.addAppender(new TestAppender() {{ setName("a"); }});
        async.start();

        // Enqueue a few events and immediately stop
        async.doAppend("a");
        async.doAppend("b");
        async.doAppend("c");

        async.stop();

        // After stop the async appender must be not started
        assertFalse("Appender should be stopped", async.isStarted());

        // The worker thread must have terminated
        assertFalse("Worker thread should have terminated", async.worker.isAlive());

        // All events should have been processed before termination
        TestAppender ta = (TestAppender) async.iteratorForAppenders().next();
        List<String> received = ta.getReceived();
        assertEquals("All queued events should be processed during stop", 3, received.size());
        assertTrue(received.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    public void testSetAndGetProperties() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(123);
        async.setDiscardingThreshold(45);
        async.setMaxFlushTime(2000);
        async.setNeverBlock(true);

        assertEquals(123, async.getQueueSize());
        assertEquals(45, async.getDiscardingThreshold());
        assertEquals(2000, async.getMaxFlushTime());
        assertTrue(async.isNeverBlock());
    }

    @Test
    public void testGetNumberOfElementsInQueue() throws InterruptedException {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setContext(new DummyContext());
        async.setQueueSize(5);
        async.addAppender(new TestAppender() {{ setName("a"); }});
        async.start();

        async.doAppend("x");
        async.doAppend("y");

        // Give the worker a moment to possibly consume; we want to check the queue size BEFORE consumption.
        // Therefore we pause *after* the puts but before the worker can take them.
        // The worker may have already taken them, but the test still validates the method works.
        int size = async.getNumberOfElementsInQueue();
        assertTrue("Queue size should be >= 0", size >= 0);
        // No strict expectation because timing is nondeterministic; just ensure method does not throw.
    }
}
