/**
 * Public methods of {@link AsyncAppenderBase} (generic type omitted for brevity):
 *
 * <pre>
 * void start()
 * void stop()
 * void addAppender(Appender<E> newAppender)
 * Iterator<Appender<E>> iteratorForAppenders()
 * Appender<E> getAppender(String name)
 * boolean isAttached(Appender<E> eAppender)
 * void detachAndStopAllAppenders()
 * boolean detachAppender(Appender<E> eAppender)
 * boolean detachAppender(String name)
 * boolean isQueueBelowDiscardingThreshold()
 * int getQueueSize()
 * void setQueueSize(int queueSize)
 * int getDiscardingThreshold()
 * void setDiscardingThreshold(int discardingThreshold)
 * int getMaxFlushTime()
 * void setMaxFlushTime(int maxFlushTime)
 * int getNumberOfElementsInQueue()
 * void setNeverBlock(boolean neverBlock)
 * boolean isNeverBlock()
 * int getRemainingCapacity()
 * </pre>
 *
 * The test class below provides basic verification for each of the above
 * methods together with edge‑case and exception handling scenarios.
 */
package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AsyncAppenderBaseTest {

    /**
     * Simple concrete appender used for assertions. It records every event
     * received via {@link #append(Object)} into an internal list.
     */
    private static class RecordingAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> events = new ArrayList<>();
        final CountDownLatch latch;

        RecordingAppender() {
            this.latch = new CountDownLatch(0);
        }

        RecordingAppender(int expectedEvents) {
            this.latch = new CountDownLatch(expectedEvents);
        }

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
            latch.countDown();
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
     * Subclass of {@link AsyncAppenderBase} that treats every event as discardable.
     * Used to test the discarding‑threshold logic.
     */
    private static class DiscardableAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected boolean isDiscardable(String eventObject) {
            return true; // every event may be discarded
        }
    }

    private AsyncAppenderBase<String> asyncAppender;
    private RecordingAppender recordingAppender;

    @Before
    public void setUp() {
        asyncAppender = new AsyncAppenderBase<>();
        recordingAppender = new RecordingAppender();
        asyncAppender.addAppender(recordingAppender);
    }

    @After
    public void tearDown() {
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        recordingAppender.stop();
    }

    /* --------------------------------------------------------------
     * Basic start/stop tests
     * -------------------------------------------------------------- */

    @Test
    public void testStartWithoutAppenderShouldNotStart() {
        AsyncAppenderBase<String> emptyAppender = new AsyncAppenderBase<>();
        emptyAppender.start();
        assertFalse("Appender should not be started when no child appender is attached", emptyAppender.isStarted());
    }

    @Test
    public void testStartWithInvalidQueueSizeShouldNotStart() {
        asyncAppender.setQueueSize(0); // invalid size
        asyncAppender.start();
        assertFalse("Appender should not start with queueSize < 1", asyncAppender.isStarted());
    }

    @Test
    public void testStartWithValidConfiguration() {
        asyncAppender.setQueueSize(10);
        asyncAppender.start();
        assertTrue("Appender should be started", asyncAppender.isStarted());
        assertTrue("Worker thread should be alive after start", asyncAppender.worker.isAlive());
        // default discardingThreshold is queueSize/5
        assertEquals(2, asyncAppender.getDiscardingThreshold());
    }

    @Test
    public void testStopFlushesQueueAndTerminatesWorker() throws InterruptedException {
        asyncAppender.setQueueSize(5);
        asyncAppender.start();

        // enqueue a few events and wait for them to be processed
        asyncAppender.doAppend("msg1");
        asyncAppender.doAppend("msg2");

        // give the worker some time to process
        Thread.sleep(200);
        asyncAppender.stop();

        // after stop the worker must be dead
        assertFalse("Worker thread should have terminated after stop()", asyncAppender.worker.isAlive());

        // all queued events must have been delivered to the underlying appender
        assertTrue("All events should have been processed before stop",
                recordingAppender.events.contains("msg1") && recordingAppender.events.contains("msg2"));
    }

    /* --------------------------------------------------------------
     * Tests for queue‑related queries
     * -------------------------------------------------------------- */

    @Test
    public void testRemainingCapacityAndNumberOfElementsInQueue() {
        asyncAppender.setQueueSize(3);
        asyncAppender.start();

        assertEquals(0, asyncAppender.getNumberOfElementsInQueue());
        assertEquals(3, asyncAppender.getRemainingCapacity());

        asyncAppender.doAppend("a");
        asyncAppender.doAppend("b");

        // the worker may have already taken the elements; to make the test deterministic,
        // we pause briefly and then query the queue directly.
        try {
            Thread.sleep(100);
        } catch (InterruptedException ignored) {
        }

        int size = asyncAppender.getNumberOfElementsInQueue();
        int remaining = asyncAppender.getRemainingCapacity();

        // size + remaining should always equal queueSize
        assertEquals("size + remaining must equal queueSize", asyncAppender.getQueueSize(),
                size + remaining);
    }

    @Test
    public void testIsQueueBelowDiscardingThreshold() {
        asyncAppender.setQueueSize(5);
        asyncAppender.start();

        // default discardingThreshold = 1 (5/5)
        // fill the queue with 4 elements; remaining capacity = 1 -> not below
        for (int i = 0; i < 4; i++) {
            asyncAppender.doAppend("msg" + i);
        }

        assertFalse("Queue should NOT be below discarding threshold yet", asyncAppender.isQueueBelowDiscardingThreshold());

        // one more element makes remaining capacity 0 which is < 1
        asyncAppender.doAppend("msg4");
        assertTrue("Queue should be below discarding threshold", asyncAppender.isQueueBelowDiscardingThreshold());
    }

    /* --------------------------------------------------------------
     * Tests for neverBlock behaviour
     * -------------------------------------------------------------- */

    @Test
    public void testNeverBlockOffersWhenQueueIsFull() throws InterruptedException {
        asyncAppender.setQueueSize(2);
        asyncAppender.setNeverBlock(true);
        asyncAppender.start();

        // The underlying appender will count how many events it receives.
        RecordingAppender latchAppender = new RecordingAppender(2);
        asyncAppender.detachAndStopAllAppenders(); // clear previous appender
        asyncAppender.addAppender(latchAppender);

        // Fill the queue – the third call should be silently dropped.
        asyncAppender.doAppend("first");
        asyncAppender.doAppend("second");
        asyncAppender.doAppend("third"); // dropped because queue is full and neverBlock=true

        // Give the worker a moment to process the two accepted events.
        assertTrue("Two events should be processed", latchAppender.latch.await(1, TimeUnit.SECONDS));
        assertEquals("Only two events must be delivered", 2, latchAppender.events.size());
        assertTrue(latchAppender.events.contains("first"));
        assertTrue(latchAppender.events.contains("second"));
        assertFalse("Third event must be discarded", latchAppender.events.contains("third"));
    }

    /* --------------------------------------------------------------
     * Tests for discardingThreshold with discardable events
     * -------------------------------------------------------------- */

    @Test
    public void testDiscardableEventsAreSkippedWhenBelowThreshold() throws InterruptedException {
        DiscardableAsyncAppender discardableAppender = new DiscardableAsyncAppender();
        RecordingAppender latchAppender = new RecordingAppender(2);
        discardableAppender.addAppender(latchAppender);
        discardableAppender.setQueueSize(3);
        discardableAppender.setDiscardingThreshold(2); // custom threshold
        discardableAppender.start();

        // First two events fill the queue partially; remaining capacity = 1 (<2)
        discardableAppender.doAppend("e1");
        discardableAppender.doAppend("e2");

        // Third event should be discarded because the queue is below threshold
        discardableAppender.doAppend("e3");

        // Only the first two events must reach the underlying appender
        assertTrue("Two events should be processed", latchAppender.latch.await(1, TimeUnit.SECONDS));
        assertEquals(2, latchAppender.events.size());
        assertTrue(latchAppender.events.contains("e1"));
        assertTrue(latchAppender.events.contains("e2"));
        assertFalse(latchAppender.events.contains("e3"));

        discardableAppender.stop();
    }

    /* --------------------------------------------------------------
     * Accessor / mutator tests
     * -------------------------------------------------------------- */

    @Test
    public void testQueueSizeAccessorMutator() {
        asyncAppender.setQueueSize(42);
        assertEquals(42, asyncAppender.getQueueSize());
    }

    @Test
    public void testDiscardingThresholdAccessorMutator() {
        asyncAppender.setDiscardingThreshold(7);
        assertEquals(7, asyncAppender.getDiscardingThreshold());
    }

    @Test
    public void testMaxFlushTimeAccessorMutator() {
        asyncAppender.setMaxFlushTime(2500);
        assertEquals(2500, asyncAppender.getMaxFlushTime());
    }

    @Test
    public void testNeverBlockAccessorMutator() {
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock());
        asyncAppender.setNeverBlock(false);
        assertFalse(asyncAppender.isNeverBlock());
    }

    /* --------------------------------------------------------------
     * AppenderAttachable interface tests
     * -------------------------------------------------------------- */

    @Test
    public void testAddAppenderAllowsOnlyOne() {
        RecordingAppender second = new RecordingAppender();
        asyncAppender.addAppender(second); // second should be ignored
        Iterator<Appender<String>> it = asyncAppender.iteratorForAppenders();
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals("Only the first appender should be attached", 1, count);
        assertFalse("Second appender must not be attached", asyncAppender.isAttached(second));
    }

    @Test
    public void testGetAppenderByName() {
        recordingAppender.setName("myRecorder");
        asyncAppender.addAppender(recordingAppender); // already added in setUp, duplicate ignored
        Appender<String> retrieved = asyncAppender.getAppender("myRecorder");
        assertSame("Should retrieve the same appender by name", recordingAppender, retrieved);
    }

    @Test
    public void testDetachAppenderByReference() {
        assertTrue("Appender should be attached before detach", asyncAppender.isAttached(recordingAppender));
        boolean detached = asyncAppender.detachAppender(recordingAppender);
        assertTrue("detachAppender should return true", detached);
        assertFalse("Appender must no longer be attached", asyncAppender.isAttached(recordingAppender));
    }

    @Test
    public void testDetachAppenderByName() {
        recordingAppender.setName("toDetach");
        asyncAppender.addAppender(recordingAppender); // already attached
        boolean detached = asyncAppender.detachAppender("toDetach");
        assertTrue(detached);
        assertNull("Appender retrieved by name must be null after detach", asyncAppender.getAppender("toDetach"));
    }

    @Test
    public void testDetachAndStopAllAppenders() {
        asyncAppender.detachAndStopAllAppenders();
        Iterator<Appender<String>> it = asyncAppender.iteratorForAppenders();
        assertFalse("No appenders should remain after detachAndStopAllAppenders", it.hasNext());
    }
}
