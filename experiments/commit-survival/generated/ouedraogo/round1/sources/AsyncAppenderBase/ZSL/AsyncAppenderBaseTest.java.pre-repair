package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AsyncAppenderBaseTest {

    /**
     * Simple concrete appender that records received events.
     */
    private static class RecordingAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> events = Collections.synchronizedList(new ArrayList<>());

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }
    }

    /**
     * Appender that blocks on each append until a latch is released.
     * This allows us to keep items in the async queue while we test discarding logic.
     */
    private static class BlockingAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> events = Collections.synchronizedList(new ArrayList<>());
        final CountDownLatch latch;

        BlockingAppender(CountDownLatch latch) {
            this.latch = latch;
        }

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
            try {
                // block until the test releases the latch
                latch.await();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Subclass of AsyncAppenderBase that treats the literal string "DISCARD"
     * as discardable.
     */
    private static class TestableAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected boolean isDiscardable(String eventObject) {
            return "DISCARD".equals(eventObject);
        }
    }

    private TestableAsyncAppender asyncAppender;
    private RecordingAppender recordingAppender;

    @Before
    public void setUp() {
        asyncAppender = new TestableAsyncAppender();
        asyncAppender.setName("TestAsync");
        recordingAppender = new RecordingAppender();
        recordingAppender.setName("Recorder");
    }

    @After
    public void tearDown() {
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    @Test
    public void startFailsWhenNoAppenderAttached() {
        asyncAppender.start();
        assertFalse("AsyncAppender should not start without an attached appender", asyncAppender.isStarted());
    }

    @Test
    public void startSucceedsWhenAppenderAttached() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();
        assertTrue("AsyncAppender should be started", asyncAppender.isStarted());
        // Worker thread should be alive
        assertTrue("Worker thread should be alive after start", asyncAppender.worker.isAlive());
    }

    @Test
    public void asyncEventIsDeliveredToAttachedAppender() throws Exception {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        asyncAppender.doAppend("hello");
        // Give the worker thread a moment to process the event
        Thread.sleep(200);

        assertEquals("Recorder should have received exactly one event", 1, recordingAppender.events.size());
        assertEquals("hello", recordingAppender.events.get(0));
    }

    @Test
    public void neverBlockCausesOfferAndPotentialDropWhenQueueFull() throws Exception {
        // Queue size = 2, neverBlock = true
        asyncAppender.setQueueSize(2);
        asyncAppender.setNeverBlock(true);
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        // Fill the queue completely
        asyncAppender.doAppend("msg1");
        asyncAppender.doAppend("msg2");
        // Queue is now full; the next offer should be dropped
        asyncAppender.doAppend("msg3"); // this should be silently discarded

        // Allow the worker to process whatever is in the queue
        Thread.sleep(300);

        // Only the first two messages should have been delivered
        assertEquals(2, recordingAppender.events.size());
        assertTrue(recordingAppender.events.contains("msg1"));
        assertTrue(recordingAppender.events.contains("msg2"));
        assertFalse(recordingAppender.events.contains("msg3"));
    }

    @Test
    public void discardingThresholdPreventsDiscardableEventsWhenQueueNearlyFull() throws Exception {
        // Queue size 5, discardingThreshold 4 (i.e., when remaining capacity < 4)
        asyncAppender.setQueueSize(5);
        asyncAppender.setDiscardingThreshold(4);
        asyncAppender.setNeverBlock(true); // avoid blocking the test thread

        // Latch to block the worker so the queue does not drain while we test
        CountDownLatch blockLatch = new CountDownLatch(1);
        BlockingAppender blockingAppender = new BlockingAppender(blockLatch);
        blockingAppender.setName("Blocker");

        asyncAppender.addAppender(blockingAppender);
        asyncAppender.start();

        // Fill the queue partially (2 events). Remaining capacity = 3 (<4) => discarding applies
        asyncAppender.doAppend("A");
        asyncAppender.doAppend("B");
        // This event is discardable and should be ignored
        asyncAppender.doAppend("DISCARD");
        // Non‑discardable event should still be queued
        asyncAppender.doAppend("C");

        // Release the worker so it can finish processing
        blockLatch.countDown();

        // Wait a bit for processing to complete
        Thread.sleep(300);

        // Verify that the discardable event never reached the appender
        assertFalse("Discardable event should not be recorded", blockingAppender.events.contains("DISCARD"));
        // Verify that the other events are present
        assertTrue(blockingAppender.events.contains("A"));
        assertTrue(blockingAppender.events.contains("B"));
        assertTrue(blockingAppender.events.contains("C"));
    }

    @Test
    public void stopFlushesRemainingEventsAndDetachesAppender() throws Exception {
        asyncAppender.setQueueSize(3);
        asyncAppender.setNeverBlock(true);
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        asyncAppender.doAppend("one");
        asyncAppender.doAppend("two");
        // Do not give the worker a chance to process; we will stop immediately
        asyncAppender.stop();

        // After stop, the worker should have flushed any remaining events
        // The RecordingAppender should have received both events
        assertEquals(2, recordingAppender.events.size());
        assertTrue(recordingAppender.events.contains("one"));
        assertTrue(recordingAppender.events.contains("two"));

        // The async appender must be stopped and its attached appender detached
        assertFalse(asyncAppender.isStarted());
        assertFalse(asyncAppender.isAttached(recordingAppender));
    }

    @Test
    public void addAppenderOnlyAcceptsFirstAppender() {
        RecordingAppender first = new RecordingAppender();
        first.setName("first");
        RecordingAppender second = new RecordingAppender();
        second.setName("second");

        asyncAppender.addAppender(first);
        asyncAppender.addAppender(second); // should be ignored

        Iterator<Appender<String>> it = asyncAppender.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals("first", it.next().getName());
        assertFalse(it.hasNext());

        // Verify that only the first appender is attached
        assertTrue(asyncAppender.isAttached(first));
        assertFalse(asyncAppender.isAttached(second));
    }

    @Test
    public void detachAppenderWorksCorrectly() {
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        // Verify attached
        assertTrue(asyncAppender.isAttached(recordingAppender));

        // Detach by reference
        boolean detached = asyncAppender.detachAppender(recordingAppender);
        assertTrue(detached);
        assertFalse(asyncAppender.isAttached(recordingAppender));

        // Detach by name (should be false because already detached)
        boolean detachedByName = asyncAppender.detachAppender("Recorder");
        assertFalse(detachedByName);
    }

    @Test
    public void gettersAndSettersReflectState() {
        asyncAppender.setQueueSize(42);
        assertEquals(42, asyncAppender.getQueueSize());

        asyncAppender.setDiscardingThreshold(10);
        assertEquals(10, asyncAppender.getDiscardingThreshold());

        asyncAppender.setMaxFlushTime(500);
        assertEquals(500, asyncAppender.getMaxFlushTime());

        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock());

        asyncAppender.setNeverBlock(false);
        assertFalse(asyncAppender.isNeverBlock());
    }

    @Test
    public void queueMetricsReflectCurrentQueueState() throws Exception {
        asyncAppender.setQueueSize(4);
        asyncAppender.setNeverBlock(true);
        asyncAppender.addAppender(recordingAppender);
        asyncAppender.start();

        asyncAppender.doAppend("e1");
        asyncAppender.doAppend("e2");

        // At this point 2 elements are in the queue (may be already taken by worker,
        // but with neverBlock the queue will still hold them until the worker processes)
        int size = asyncAppender.getNumberOfElementsInQueue();
        int remaining = asyncAppender.getRemainingCapacity();

        // size + remaining should equal queueSize
        assertEquals(asyncAppender.getQueueSize(), size + remaining);
        // size should be <= 2 (could be less if worker already consumed)
        assertTrue(size <= 2);
    }
}
