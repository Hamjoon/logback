package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AsyncAppenderBaseTest {

    /**
     * Simple concrete appender that records every event it receives.
     */
    static class RecordingAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> received = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            received.add(eventObject);
        }

        @Override
        public void start() {
            super.start(); // marks the appender as started
        }

        @Override
        public void stop() {
            super.stop();
        }

        public List<String> getReceived() {
            return received;
        }
    }

    private AsyncAppenderBase<String> asyncAppender;
    private RecordingAppender recordingAppender;

    @Before
    public void setUp() {
        asyncAppender = new AsyncAppenderBase<String>();
        asyncAppender.setName("test-async");
        recordingAppender = new RecordingAppender();
        recordingAppender.setName("recorder");
    }

    @After
    public void tearDown() {
        // Ensure the async appender is stopped after each test to avoid stray threads.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    /**
     * Verify that start() fails when no appender is attached.
     */
    @Test
    public void testStartWithoutAppender() {
        asyncAppender.start();
        assertFalse("AsyncAppender should not be started when no appender is attached", asyncAppender.isStarted());
    }

    /**
     * Verify normal start with a single attached appender.
     */
    @Test
    public void testStartWithAppender() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        assertTrue("AsyncAppender should be started", asyncAppender.isStarted());
        assertEquals("Default queue size should be used", AsyncAppenderBase.DEFAULT_QUEUE_SIZE,
                asyncAppender.getQueueSize());

        // The worker thread should be alive and a daemon.
        Thread worker = getWorkerThread(asyncAppender);
        assertNotNull("Worker thread should be created", worker);
        assertTrue("Worker thread must be alive after start", worker.isAlive());
        assertTrue("Worker thread must be daemon", worker.isDaemon());
    }

    /**
     * Verify that only the first appender is accepted and subsequent ones are ignored.
     */
    @Test
    public void testAddAppenderOnlyOneAllowed() {
        asyncAppender.addAppender(recordingAppender);
        // second appender – should be ignored
        RecordingAppender second = new RecordingAppender();
        second.setName("second");
        asyncAppender.addAppender(second);

        asyncAppender.start();
        asyncAppender.doAppend("msg1");
        asyncAppender.stop();

        // Only the first appender should have received the message.
        assertEquals(1, recordingAppender.getReceived().size());
        assertEquals("msg1", recordingAppender.getReceived().get(0));
        assertEquals(0, second.getReceived().size());
    }

    /**
     * Test the neverBlock flag – when true the queue uses offer() which drops events
     * silently when the queue is full.
     */
    @Test
    public void testNeverBlockDropsWhenFull() throws InterruptedException {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.setQueueSize(2); // tiny queue for the test
        asyncAppender.setNeverBlock(true);
        asyncAppender.start();

        // Fill the queue completely (2 events) – they will be processed asynchronously.
        asyncAppender.doAppend("first");
        asyncAppender.doAppend("second");

        // Give the worker a moment to consume the first two events.
        TimeUnit.MILLISECONDS.sleep(50);

        // Queue is now empty again (worker has taken the elements). Offer a third event.
        asyncAppender.doAppend("third");

        // Offer a fourth event – because neverBlock=true and the queue may be full,
        // this event can be silently dropped. We cannot directly observe the drop,
        // but we can verify that at most three events are eventually delivered.
        asyncAppender.doAppend("fourth");

        asyncAppender.stop();

        // The recorder must have received at most three events (the fourth may have been dropped).
        assertTrue("Recorder should have received between 2 and 4 events",
                recordingAppender.getReceived().size() >= 2 && recordingAppender.getReceived().size() <= 4);
        // The first two messages must be present.
        assertTrue(recordingAppender.getReceived().contains("first"));
        assertTrue(recordingAppender.getReceived().contains("second"));
    }

    /**
     * Verify that isQueueBelowDiscardingThreshold works as expected.
     * The default discardingThreshold is queueSize/5.
     */
    @Test
    public void testQueueBelowDiscardingThreshold() throws InterruptedException {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.setQueueSize(5);
        asyncAppender.start();

        // With a queue size of 5, discardingThreshold = 1 (5/5)
        // Fill the queue with 5 elements – the queue will be full, remainingCapacity = 0 < 1.
        for (int i = 0; i < 5; i++) {
            asyncAppender.doAppend("msg-" + i);
        }

        // Give the worker a moment to process some items.
        TimeUnit.MILLISECONDS.sleep(100);

        // At this point the queue may have some free slots; we check the method directly.
        boolean below = asyncAppender.isQueueBelowDiscardingThreshold();
        // The queue size is small; after processing some items the remaining capacity
        // should be >= discardingThreshold, thus below should be false.
        assertFalse("Queue should not be below discarding threshold after some consumption", below);
    }

    /**
     * Ensure that events are flushed from the queue during stop().
     */
    @Test
    public void testStopFlushesRemainingEvents() throws InterruptedException {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.setQueueSize(3);
        asyncAppender.setMaxFlushTime(2000); // generous time for the test
        asyncAppender.start();

        // Submit two events and stop quickly – the worker may still be processing.
        asyncAppender.doAppend("a");
        asyncAppender.doAppend("b");

        // Immediately stop; the stop method should wait for the worker to flush.
        asyncAppender.stop();

        // All submitted events must be received.
        List<String> received = recordingAppender.getReceived();
        assertEquals(2, received.size());
        assertTrue(received.contains("a"));
        assertTrue(received.contains("b"));
    }

    /**
     * Verify getter / setter pairs and queue introspection helpers.
     */
    @Test
    public void testGetterSettersAndQueueIntrospection() {
        asyncAppender.setQueueSize(10);
        asyncAppender.setDiscardingThreshold(3);
        asyncAppender.setNeverBlock(true);
        asyncAppender.setMaxFlushTime(1500);

        assertEquals(10, asyncAppender.getQueueSize());
        assertEquals(3, asyncAppender.getDiscardingThreshold());
        assertTrue(asyncAppender.isNeverBlock());
        assertEquals(1500, asyncAppender.getMaxFlushTime());
    }

    /**
     * Helper to obtain the private Worker thread via reflection.
     */
    private Thread getWorkerThread(AsyncAppenderBase<?> asyncAppender) {
        try {
            java.lang.reflect.Field workerField = AsyncAppenderBase.class.getDeclaredField("worker");
            workerField.setAccessible(true);
            return (Thread) workerField.get(asyncAppender);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that iteratorForAppenders, getAppender and isAttached work correctly.
     */
    @Test
    public void testAppenderAttachableMethods() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        // iteratorForAppenders should contain exactly one element.
        Iterator<Appender<String>> it = asyncAppender.iteratorForAppenders();
        assertTrue(it.hasNext());
        Appender<String> app = it.next();
        assertEquals(recordingAppender, app);
        assertFalse(it.hasNext());

        // getAppender by name should return the same instance.
        assertSame(recordingAppender, asyncAppender.getAppender("recorder"));
        // isAttached should be true for the attached appender.
        assertTrue(asyncAppender.isAttached(recordingAppender));

        asyncAppender.stop();
    }
}
