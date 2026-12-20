package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AsyncAppenderBase}.
 * <p>
 * The tests use a concrete {@link String} event type and a minimal {@link Appender}
 * implementation that records received events in a {@link List}.
 * No external mocking frameworks are used – only real objects constructed from the
 * public API of the library.
 * </p>
 */
public class AsyncAppenderBaseTest {

    /**
     * Simple {@link Appender} implementation that stores received events.
     */
    private static class RecordingAppender extends ContextAwareBase implements Appender<String> {

        private final String name;
        private final List<String> received = new ArrayList<>();
        private boolean started = false;

        RecordingAppender(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            // name is final for the test – ignore.
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void doAppend(String event) {
            // The contract of Appender is to honour the filter chain etc.
            // For the test we simply record the event.
            received.add(event);
        }

        List<String> getReceived() {
            return received;
        }
    }

    /**
     * Helper to obtain the private {@code blockingQueue} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <E> java.util.concurrent.BlockingQueue<E> getBlockingQueue(AsyncAppenderBase<E> async) throws Exception {
        Field f = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        f.setAccessible(true);
        return (java.util.concurrent.BlockingQueue<E>) f.get(async);
    }

    @Test
    public void testAddAppenderAcceptsOnlyOne() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        RecordingAppender a1 = new RecordingAppender("first");
        async.addAppender(a1);
        assertNotNull("first appender must be attached", async.getAppender("first"));

        RecordingAppender a2 = new RecordingAppender("second");
        async.addAppender(a2);
        // second appender is ignored – getAppender should return null
        assertNull("second appender must be ignored", async.getAppender("second"));

        // iterator should contain only the first appender
        Iterator<Appender<String>> it = async.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals("first", it.next().getName());
        assertFalse(it.hasNext());
    }

    @Test
    public void testStartWithoutAppenderDoesNotStart() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.start();

        // No appender attached → start must have failed
        assertFalse("AsyncAppenderBase must not be started without an attached appender", async.isStarted());

        // The internal queue must remain null
        assertNull("blockingQueue should be null when start fails", getBlockingQueue(async));
    }

    @Test
    public void testStartInitialisesQueueAndThreshold() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(10);
        RecordingAppender appender = new RecordingAppender("app");
        async.addAppender(appender);

        async.start();

        assertTrue("AsyncAppenderBase should be started", async.isStarted());
        assertEquals(10, async.getQueueSize());

        // default discardingThreshold = queueSize / 5
        assertEquals(2, async.getDiscardingThreshold());

        // remaining capacity should equal the queue size initially
        assertEquals(10, async.getRemainingCapacity());

        // internal queue must be an ArrayBlockingQueue of the requested size
        java.util.concurrent.BlockingQueue<String> q = getBlockingQueue(async);
        assertNotNull(q);
        assertEquals(10, q.remainingCapacity() + q.size());
    }

    @Test
    public void testAppendAndFlushOnStop() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setNeverBlock(true); // make puts non‑blocking for deterministic test
        async.setQueueSize(5);
        RecordingAppender appender = new RecordingAppender("app");
        async.addAppender(appender);

        async.start();

        async.doAppend("msg1");
        async.doAppend("msg2");
        async.doAppend("msg3");

        // stop should flush all queued events to the attached appender
        async.stop();

        List<String> received = appender.getReceived();
        assertEquals("All three messages must be delivered", 3, received.size());
        assertEquals("msg1", received.get(0));
        assertEquals("msg2", received.get(1));
        assertEquals("msg3", received.get(2));
    }

    @Test
    public void testNeverBlockDropsWhenQueueIsFull() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setNeverBlock(true);
        async.setQueueSize(2); // very small queue
        RecordingAppender appender = new RecordingAppender("app");
        async.addAppender(appender);
        async.start();

        // Queue can hold only two elements; the third offer will be dropped
        async.doAppend("first");
        async.doAppend("second");
        async.doAppend("third"); // should be dropped

        async.stop();

        List<String> received = appender.getReceived();
        assertEquals("Only two events should be delivered", 2, received.size());
        assertTrue(received.contains("first"));
        assertTrue(received.contains("second"));
        assertFalse("Third event must be dropped", received.contains("third"));
    }

    @Test
    public void testIsQueueBelowDiscardingThreshold() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setNeverBlock(true);
        async.setQueueSize(10); // discardingThreshold will become 2 (10/5)
        RecordingAppender appender = new RecordingAppender("app");
        async.addAppender(appender);
        async.start();

        // Fill the queue to 9 elements → remaining capacity = 1 < discardingThreshold (2)
        for (int i = 0; i < 9; i++) {
            async.doAppend("msg-" + i);
        }

        assertTrue("Queue should be below discarding threshold", async.isQueueBelowDiscardingThreshold());

        async.stop();
    }

    @Test
    public void testSetAndGetProperties() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();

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

    @Test
    public void testDetachAndStopAllAppenders() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        RecordingAppender appender = new RecordingAppender("app");
        async.addAppender(appender);
        async.start();

        // The attached appender should be started by the AsyncAppenderBase.start()
        assertTrue(appender.isStarted());

        async.detachAndStopAllAppenders();

        // After detaching, the appender must be stopped
        assertFalse(appender.isStarted());

        // Subsequent stop of async should not throw
        async.stop();
    }
}
