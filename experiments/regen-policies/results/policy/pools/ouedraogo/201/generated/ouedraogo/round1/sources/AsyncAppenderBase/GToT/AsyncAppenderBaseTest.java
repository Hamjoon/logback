package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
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
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link AsyncAppenderBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Lifecycle (start / stop) handling, including error paths.</li>
 *   <li>Queue behaviour (capacity, never‑block mode, discarding threshold).</li>
 *   <li>Correct forwarding of events to the attached appender.</li>
 *   <li>Getter / setter contracts.</li>
 *   <li>Edge cases such as a full queue when {@code neverBlock} is true.</li>
 *   <li>Verification that the internal {@code Worker} thread flushes remaining events on stop.</li>
 * </ul>
 *
 * No external mocking frameworks are used – real concrete implementations
 * of the required Logback interfaces are supplied inside the test class.
 */
public class AsyncAppenderBaseTest {

    /** Simple concrete {@link Appender} that records received events. */
    private static class RecordingAppender implements Appender<String>, LifeCycle, ContextAware {

        private final List<String> received = new ArrayList<>();
        private String name;
        private boolean started = false;
        private Context context;

        RecordingAppender(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public void doAppend(String event) throws LogbackException {
            // UnsynchronizedAppenderBase will call our protected append() method,
            // but we also expose a direct path for completeness.
            received.add(event);
        }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }

        @Override public void setContext(Context context) { this.context = context; }

        @Override public Context getContext() { return context; }

        @Override public void addStatus(Status status) { /* no‑op */ }

        @Override public void addInfo(String msg) { /* no‑op */ }

        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }

        @Override public void addWarn(String msg) { /* no‑op */ }

        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }

        @Override public void addError(String msg) { /* no‑op */ }

        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }

        List<String> getReceived() { return received; }
    }

    /** Helper to obtain private fields via reflection. */
    private static <T> T getPrivateField(Object target, String fieldName, Class<T> type) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return type.cast(f.get(target));
    }

    /** Waits up to {@code timeoutMs} for the given condition to become true. */
    private static void awaitCondition(java.util.function.BooleanSupplier condition, long timeoutMs) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (condition.getAsBoolean()) {
                return;
            }
            Thread.sleep(10);
        }
        fail("Condition not met within timeout");
    }

    // -------------------------------------------------------------------------
    //  Getter / Setter tests
    // -------------------------------------------------------------------------

    @Test
    public void testQueueSizeGetterAndSetter() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(123);
        assertEquals(123, async.getQueueSize());
    }

    @Test
    public void testDiscardingThresholdGetterAndSetter() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setDiscardingThreshold(42);
        assertEquals(42, async.getDiscardingThreshold());
    }

    @Test
    public void testMaxFlushTimeGetterAndSetter() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setMaxFlushTime(777);
        assertEquals(777, async.getMaxFlushTime());
    }

    @Test
    public void testNeverBlockGetterAndSetter() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setNeverBlock(true);
        assertTrue(async.isNeverBlock());
        async.setNeverBlock(false);
        assertFalse(async.isNeverBlock());
    }

    // -------------------------------------------------------------------------
    //  Lifecycle tests
    // -------------------------------------------------------------------------

    @Test
    public void testStartWithoutAppenderDoesNotStart() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.start();

        // No appender attached -> start should have been aborted.
        assertFalse(async.isStarted());

        // Worker thread should not be alive.
        Thread worker = getPrivateField(async, "worker", Thread.class);
        assertFalse(worker.isAlive());
    }

    @Test
    public void testStartWithAppenderInitialisesQueueAndWorker() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        RecordingAppender app = new RecordingAppender("recorder");
        async.addAppender(app);
        async.start();

        assertTrue(async.isStarted());

        // Queue should be non‑null and have the default capacity.
        BlockingQueue<String> queue = getPrivateField(async, "blockingQueue", BlockingQueue.class);
        assertNotNull(queue);
        assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, queue.remainingCapacity() + queue.size());

        // Worker thread must be alive and daemon.
        Thread worker = getPrivateField(async, "worker", Thread.class);
        assertTrue(worker.isAlive());
        assertTrue(worker.isDaemon());
    }

    @Test
    public void testStopFlushesRemainingEvents() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(5);
        async.setNeverBlock(true); // avoid blocking on put
        RecordingAppender app = new RecordingAppender("recorder");
        async.addAppender(app);
        async.start();

        // Fill the queue with two events.
        async.doAppend("first");
        async.doAppend("second");

        // At this point the worker may not have processed them yet.
        assertEquals(0, app.getReceived().size());

        async.stop();

        // After stop, the worker should have flushed both events.
        assertThat(app.getReceived(), contains("first", "second"));
        assertFalse(async.isStarted());

        Thread worker = getPrivateField(async, "worker", Thread.class);
        assertFalse(worker.isAlive());
    }

    // -------------------------------------------------------------------------
    //  Queue / Worker behaviour tests
    // -------------------------------------------------------------------------

    @Test
    public void testAppendForwardsEventToAttachedAppender() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(10);
        RecordingAppender app = new RecordingAppender("recorder");
        async.addAppender(app);
        async.start();

        async.doAppend("event-1");
        async.doAppend("event-2");

        // Wait a short time for the worker to consume the events.
        awaitCondition(() -> app.getReceived().size() == 2, 2000);

        assertThat(app.getReceived(), contains("event-1", "event-2"));
    }

    @Test
    public void testNeverBlockDropsEventWhenQueueFull() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(2);
        async.setNeverBlock(true); // use non‑blocking offer()
        RecordingAppender app = new RecordingAppender("recorder");
        async.addAppender(app);
        async.start();

        // Fill the queue completely.
        async.doAppend("e1");
        async.doAppend("e2");

        // Queue is now full; next event should be silently dropped.
        async.doAppend("dropped");

        // Allow worker to process the two enqueued events.
        awaitCondition(() -> app.getReceived().size() == 2, 2000);

        // Verify that the dropped event never reached the appender.
        assertThat(app.getReceived(), contains("e1", "e2"));
    }

    @Test
    public void testIsQueueBelowDiscardingThresholdReflectsCapacity() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(10);
        async.start();

        // By default discardingThreshold = queueSize / 5 = 2
        // Fill the queue with 9 elements -> remaining capacity = 1 (< 2)
        for (int i = 0; i < 9; i++) {
            async.doAppend("msg-" + i);
        }

        // The worker may have consumed some events; we force the check on the
        // backing queue directly.
        BlockingQueue<String> queue = getPrivateField(async, "blockingQueue", BlockingQueue.class);
        int remaining = queue.remainingCapacity();
        boolean below = async.isQueueBelowDiscardingThreshold();

        assertEquals(1, remaining);
        assertTrue(below);
    }

    // -------------------------------------------------------------------------
    //  AppenderAttachable delegation tests
    // -------------------------------------------------------------------------

    @Test
    public void testAddAppenderAcceptsOnlyOne() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        RecordingAppender first = new RecordingAppender("first");
        RecordingAppender second = new RecordingAppender("second");

        async.addAppender(first);
        async.addAppender(second); // should be ignored

        Iterator<Appender<String>> it = async.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals("first", it.next().getName());
        assertFalse(it.hasNext());
    }

    @Test
    public void testDetachAppenderByReference() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        RecordingAppender app = new RecordingAppender("recorder");
        async.addAppender(app);
        assertTrue(async.isAttached(app));

        boolean detached = async.detachAppender(app);
        assertTrue(detached);
        assertFalse(async.isAttached(app));
    }

    @Test
    public void testDetachAppenderByName() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        RecordingAppender app = new RecordingAppender("recorder");
        async.addAppender(app);
        assertNotNull(async.getAppender("recorder"));

        boolean detached = async.detachAppender("recorder");
        assertTrue(detached);
        assertNull(async.getAppender("recorder"));
    }

    @Test
    public void testDetachAndStopAllAppenders() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        RecordingAppender app1 = new RecordingAppender("a1");
        RecordingAppender app2 = new RecordingAppender("a2");
        async.addAppender(app1);
        // add second via the underlying impl (allowed for this test)
        async.aai.addAppender(app2);

        async.detachAndStopAllAppenders();

        assertFalse(app1.isStarted());
        assertFalse(app2.isStarted());
    }

    // -------------------------------------------------------------------------
    //  Worker thread termination edge case (interrupted join)
    // -------------------------------------------------------------------------

    @Test
    public void testStopHandlesInterruptedExceptionDuringJoin() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(2);
        async.setNeverBlock(true);
        RecordingAppender app = new RecordingAppender("recorder");
        async.addAppender(app);
        async.start();

        // Fill queue to force the worker to wait on take()
        async.doAppend("msg");

        // Interrupt the current test thread before stop() so that the
        // InterruptUtil mask / unmask logic is exercised.
        Thread.currentThread().interrupt();

        // Calling stop() should clear the interrupt flag after handling it.
        async.stop();

        // The interrupt flag must be cleared for the test thread.
        assertFalse(Thread.interrupted());

        // Ensure that the worker has terminated.
        Thread worker = getPrivateField(async, "worker", Thread.class);
        assertFalse(worker.isAlive());
    }
}
