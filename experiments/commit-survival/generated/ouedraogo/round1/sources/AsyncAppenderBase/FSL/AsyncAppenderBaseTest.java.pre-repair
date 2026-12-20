package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Unit tests for {@link AsyncAppenderBase}.  The tests use only the
 * public API that is present in the supplied source code and do not rely on
 * any external mocking framework.
 */
public class AsyncAppenderBaseTest {

    /**
     * Simple concrete appender that records every event it receives.
     */
    private static class RecordingAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> received = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            received.add(eventObject);
        }

        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    /**
     * AsyncAppender that treats the literal string "DISCARD" as discardable.
     */
    private static class DiscardableAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected boolean isDiscardable(String eventObject) {
            return "DISCARD".equals(eventObject);
        }
    }

    @Test
    public void testStartWithoutAppenderDoesNotStart() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        // No appender attached – start should fail and the appender must stay stopped.
        async.start();
        assertFalse("AsyncAppenderBase should not be started when no appender is attached", async.isStarted());
    }

    @Test
    public void testStartAndStopProcessesAllEvents() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        RecordingAppender appender = new RecordingAppender();
        appender.setName("recorder");
        async.addAppender(appender);
        async.start();

        // Submit a few events.
        async.doAppend("first");
        async.doAppend("second");
        async.doAppend("third");

        // Give the worker a little time to pick up events.
        TimeUnit.MILLISECONDS.sleep(100);

        async.stop();

        // After stop the worker flushes the remaining queue, so the appender must have received all events.
        assertEquals("All events should be delivered", List.of("first", "second", "third"), appender.received);
        assertFalse("AsyncAppenderBase must be stopped", async.isStarted());
    }

    @Test
    public void testDiscardingBehaviour() throws Exception {
        DiscardableAsyncAppender async = new DiscardableAsyncAppender();
        async.setQueueSize(3);
        // Force a low discarding threshold so that the queue is considered “nearly full”.
        async.setDiscardingThreshold(2);
        RecordingAppender appender = new RecordingAppender();
        appender.setName("recorder");
        async.addAppender(appender);
        async.start();

        // Fill the queue with two non‑discardable events.
        async.doAppend("e1");
        async.doAppend("e2");

        // At this point remainingCapacity == 1  (< discardingThreshold == 2)
        // The next event is discardable and must be dropped.
        async.doAppend("DISCARD");
        assertEquals("Queue size must stay 2 after discarding a discardable event",
                2, async.getNumberOfElementsInQueue());

        // A non‑discardable event is still accepted.
        async.doAppend("e3");
        assertEquals("Queue size must be 3 after adding a non‑discardable event",
                3, async.getNumberOfElementsInQueue());

        // Stop and verify that only the three non‑discardable events were delivered.
        async.stop();
        assertEquals("Only non‑discardable events should reach the attached appender",
                List.of("e1", "e2", "e3"), appender.received);
    }

    @Test
    public void testNeverBlockDropsWhenQueueIsFull() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(2);
        async.setNeverBlock(true); // use non‑blocking offer()
        RecordingAppender appender = new RecordingAppender();
        appender.setName("recorder");
        async.addAppender(appender);
        async.start();

        // Fill the queue completely.
        async.doAppend("msg1");
        async.doAppend("msg2");
        // This third message is offered but must be dropped because the queue is full.
        async.doAppend("msg3");

        // Give the worker a moment to drain the queue.
        TimeUnit.MILLISECONDS.sleep(100);
        async.stop();

        // Only the first two messages should have been recorded.
        assertEquals("Only the first two messages should be recorded when neverBlock is true",
                List.of("msg1", "msg2"), appender.received);
    }

    @Test
    public void testWorkerFlushesRemainingEventsOnStop() throws Exception {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(5);
        RecordingAppender appender = new RecordingAppender();
        appender.setName("recorder");
        async.addAppender(appender);
        async.start();

        // Submit events but do not wait for the worker to process them.
        async.doAppend("alpha");
        async.doAppend("beta");
        async.doAppend("gamma");

        // Immediately stop – the stop method must flush the remaining queue.
        async.stop();

        // All three events must have been delivered after the flush.
        assertEquals("All queued events must be flushed on stop",
                List.of("alpha", "beta", "gamma"), appender.received);
    }

    @Test
    public void testInterruptDuringBlockingPutRestoresInterruptFlag() throws Exception {
        // Queue size 1 so the second put will block.
        final AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setQueueSize(1);
        RecordingAppender appender = new RecordingAppender();
        appender.setName("recorder");
        async.addAppender(appender);
        async.start();

        // First event occupies the only slot.
        async.doAppend("first");

        // Thread that will attempt a blocking put.
        Thread putThread = new Thread(() -> async.doAppend("second"));
        putThread.start();

        // Give the thread a moment to block on the queue.
        TimeUnit.MILLISECONDS.sleep(50);
        // Interrupt the thread while it is blocked.
        putThread.interrupt();

        // Wait for the thread to finish (it will finish after the queue is cleared on stop).
        async.stop(); // this will clear the queue, allowing the blocked put to succeed.
        putThread.join(1000);

        // The thread should have its interrupt status set after the put completes.
        assertTrue("Thread interrupt status must be restored by putUninterruptibly",
                putThread.isInterrupted());

        // Both events must have been delivered.
        assertEquals(List.of("first", "second"), appender.received);
    }
}
