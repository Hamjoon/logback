import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getRemainingCapacity_Test {

    /**
     * Shared test context
     */
    static Context context;

    /**
     * Instance under test
     */
    AsyncAppenderBase<Integer> asyncAppender;

    /**
     * A simple appender that does not process events (so they stay in the queue)
     */
//     DelayingListAppender<Integer> delayingAppender;

    /**
     * Helper appender that replaces the internal queue with one whose
     * {@code remainingCapacity()} throws {@link UnsupportedOperationException}.
     */
    class UnsupportedQueueAppender extends AsyncAppenderBase<Integer> {

        @Override
        public void start() {
            // first let the superclass create its queue
            super.start();
            // replace it with a queue whose remainingCapacity throws
            BlockingQueue<Integer> custom = new LinkedBlockingQueue<Integer>(10) {

                @Override
                public int remainingCapacity() {
                    throw new UnsupportedOperationException("remainingCapacity not supported");
                }
            };
            try {
                Field f = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
                f.setAccessible(true);
                f.set(this, custom);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /* --------------------------------------------------------------- */
    static class DelayingListAppender extends AppenderBase<Integer> {

        private final List<Integer> list = new ArrayList<>();

        @Override
        protected void append(Integer eventObject) {
            // Simulate work so that the event stays in the queue for a while
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
                // ignore
            }
            list.add(eventObject);
        }

        List<Integer> getList() {
            return list;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a fresh Context for the whole test suite
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // ---- create the AsyncAppenderBase -------------------------------------------------
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // ---- create a delaying appender ----------------------------------------------------
        delayingAppender = new DelayingListAppender();
        delayingAppender.setContext(context);
        delayingAppender.setName("delayer");
        delayingAppender.start();
        // ---- wire them together ------------------------------------------------------------
        asyncAppender.addAppender(delayingAppender);
        asyncAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the async appender first so its worker thread terminates cleanly
        if ((asyncAppender != null) && asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        // then stop the delaying appender
        if ((delayingAppender != null) && delayingAppender.isStarted()) {
            delayingAppender.stop();
        }
    }

    /**
     * Retrieves the private {@code blockingQueue} field from an {@link AsyncAppenderBase}
     * instance using reflection.
     */
    private static BlockingQueue<Integer> getBlockingQueue(AsyncAppenderBase<Integer> appender) throws Exception {
        Field field = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<Integer> q = (BlockingQueue<Integer>) field.get(appender);
        return q;
    }

    /**
     * Sets the private {@code blockingQueue} field on an {@link AsyncAppenderBase}
     * instance via reflection.
     */
    private static void setBlockingQueue(AsyncAppenderBase<Integer> appender, BlockingQueue<Integer> queue) throws Exception {
        Field field = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        field.setAccessible(true);
        field.set(appender, queue);
    }

    /**
     * Verify that, immediately after {@code start()}, the remaining capacity equals the
     * configured queue size (the default is {@link AsyncAppenderBase#DEFAULT_QUEUE_SIZE}).
     */
    @Test
    void remainingCapacityIsQueueSizeWhenEmpty() {
        int remaining = asyncAppender.getRemainingCapacity();
        assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, remaining, "Remaining capacity should equal the default queue size before any events are appended");
    }

    /**
     * Verify that the remaining capacity decreases by the number of events that have been
     * placed into the queue.  The {@link DelayingListAppender} guarantees that the events
     * stay in the queue long enough for the assertion to be reliable.
     */
    @Test
    void remainingCapacityDecreasesAfterAppendingEvents() {
        int before = asyncAppender.getRemainingCapacity();
        asyncAppender.doAppend(1);
        asyncAppender.doAppend(2);
        asyncAppender.doAppend(3);
        int after = asyncAppender.getRemainingCapacity();
        assertEquals(before - 3, after, "Remaining capacity should be reduced by the number of events placed in the queue");
    }

    /**
     * Remaining capacity on a newly started appender with default queue size.
     */
    @Test
    void remainingCapacityDefaultQueueSizeOnFreshStart() {
        assertEquals(256, asyncAppender.getRemainingCapacity(), "After start() with default queueSize (256) the remaining capacity must be 256");
    }

    /**
     * Remaining capacity after setting a custom queue size and adding a few elements.
     */
    @Test
    void remainingCapacityCustomQueueSizeAfterAppending() {
        asyncAppender.stop();
        asyncAppender.setQueueSize(10);
        asyncAppender.start();
        asyncAppender.doAppend(1);
        asyncAppender.doAppend(2);
        asyncAppender.doAppend(3);
        assertEquals(7, asyncAppender.getRemainingCapacity(), "Queue size 10 with 3 elements should leave 7 slots");
    }

    /**
     * Remaining capacity when the queue is completely full.
     */
    @Test
    void remainingCapacityWhenQueueFull() {
        asyncAppender.stop();
        asyncAppender.setQueueSize(5);
        asyncAppender.start();
        for (int i = 0; i < 5; i++) {
            asyncAppender.doAppend(i);
        }
        assertEquals(0, asyncAppender.getRemainingCapacity(), "Queue of size 5 filled with 5 elements must report 0 remaining capacity");
    }

    /**
     * Remaining capacity after attempting to overfill the queue (capacity should stay at 0).
     */
    @Test
    void remainingCapacityAfterOverfillAttempt() throws Exception {
        asyncAppender.stop();
        asyncAppender.setQueueSize(5);
        asyncAppender.start();
        BlockingQueue<Integer> q = getBlockingQueue(asyncAppender);
        for (int i = 0; i < 5; i++) {
            assertTrue(q.offer(i), "Queue should accept first 5 elements");
        }
        // sixth offer must be rejected
        assertFalse(q.offer(99), "Sixth offer must be rejected");
        assertEquals(0, asyncAppender.getRemainingCapacity(), "After overfill attempt the remaining capacity must stay 0");
    }

    /**
     * Behavior when the internal queue has not been initialized (no start()).
     */
    @Test
    void remainingCapacityWithoutStartThrowsNPE() {
        AsyncAppenderBase<Integer> fresh = new AsyncAppenderBase<>();
        fresh.setContext(context);
        // do NOT call start()
        assertThrows(NullPointerException.class, fresh::getRemainingCapacity, "Calling getRemainingCapacity() before start() should throw NPE");
    }

    /**
     * Exception when setting invalid queue size before start (zero or negative).
     */
    @ParameterizedTest(name = "queueSize={0} should cause IllegalArgumentException")
    @CsvSource({ "0", "-5" })
    void startWithInvalidQueueSizeThrowsIAE(int invalidSize) {
        asyncAppender.stop();
        asyncAppender.setQueueSize(invalidSize);
        assertThrows(IllegalArgumentException.class, asyncAppender::start, "Setting queueSize to non‑positive value must cause IllegalArgumentException");
    }

    /**
     * Remaining capacity after removing elements from the queue.
     */
    @Test
    void remainingCapacityAfterManualRemoval() throws Exception {
        asyncAppender.stop();
        asyncAppender.setQueueSize(10);
        asyncAppender.start();
        for (int i = 0; i < 5; i++) {
            asyncAppender.doAppend(i);
        }
        BlockingQueue<Integer> q = getBlockingQueue(asyncAppender);
        assertNotNull(q.poll(), "First poll should return an element");
        assertNotNull(q.poll(), "Second poll should return an element");
        assertEquals(7, asyncAppender.getRemainingCapacity(), "After removing 2 of 5 elements from a size‑10 queue, remaining capacity must be 7");
    }

    /**
     * Remaining capacity unchanged after setting queue size post‑start.
     */
    @Test
    void setQueueSizeAfterStartDoesNotChangeCapacity() {
        asyncAppender.setQueueSize(100);
        assertEquals(256, asyncAppender.getRemainingCapacity(), "Changing queueSize after start must not affect the already created queue");
    }

    /**
     * Remaining capacity after multiple start invocations.
     */
    @Test
    void multipleStartCallsDoNotAlterCapacity() {
        // second start – should be a no‑op
        asyncAppender.start();
        assertEquals(256, asyncAppender.getRemainingCapacity(), "Second start() call must leave capacity unchanged");
    }

    /**
     * Remaining capacity when {@code neverBlock} is true before start.
     */
    @Test
    void neverBlockFlagDoesNotAffectCapacity() {
        asyncAppender.stop();
        asyncAppender.setNeverBlock(true);
        asyncAppender.start();
        assertEquals(256, asyncAppender.getRemainingCapacity(), "neverBlock flag should not change the queue capacity");
    }

    /**
     * Remaining capacity after stopping the appender (queue cleared → NPE).
     */
    @Test
    void getRemainingCapacityAfterStopThrowsNPE() {
        asyncAppender.stop();
        assertThrows(NullPointerException.class, asyncAppender::getRemainingCapacity, "After stop() the internal queue is cleared; getRemainingCapacity() must throw NPE");
    }

    /**
     * Remaining capacity with a blocking queue that does not support {@code remainingCapacity()}.
     */
    @Test
    void unsupportedRemainingCapacityPropagatesException() {
        UnsupportedQueueAppender app = new UnsupportedQueueAppender();
        app.setContext(context);
        app.start();
        assertThrows(UnsupportedOperationException.class, app::getRemainingCapacity, "Exception from remainingCapacity() should propagate");
    }

    /**
     * Remaining capacity when internal queue is set to {@code null} via reflection after start.
     */
    @Test
    void nullifyQueueViaReflectionCausesNPE() throws Exception {
        setBlockingQueue(asyncAppender, null);
        assertThrows(NullPointerException.class, asyncAppender::getRemainingCapacity, "Manually nulling the internal queue must cause NPE on getRemainingCapacity()");
    }
}