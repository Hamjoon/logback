package ch.qos.logback.core;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import static org.mockito.Mockito.*;
import java.util.concurrent.ArrayBlockingQueue;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getRemainingCapacity_Test {

    // small size to make the test deterministic
    private static final int QUEUE_SIZE = 2;

    private Context context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private DelayingListAppender<Integer> delayingListAppender;

    // used by the original deterministic tests
    private static final int SMALL_QUEUE_SIZE = 2;

    private static final int DEFAULT_QUEUE_SIZE = 256;

    @BeforeEach
    void setupBeforeEach() {
        // ----- create a fresh Context -------------------------------------------------
        context = new ContextBase();
        // ----- instantiate the AsyncAppenderBase --------------------------------------
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        // forces the internal queue to have the size we want
        asyncAppenderBase.setQueueSize(QUEUE_SIZE);
        // ----- create a delaying appender so that queued events are not consumed immediately
        delayingListAppender = new DelayingListAppender<>();
        delayingListAppender.setContext(context);
        delayingListAppender.setName("delayer");
        delayingListAppender.start();
        // ----- wire everything together ------------------------------------------------
        asyncAppenderBase.addAppender(delayingListAppender);
        asyncAppenderBase.start();
        // At this point the internal BlockingQueue has been created with the requested size.
    }

    @AfterEach
    void teardownAfterEach() {
        // Gracefully stop the async appender and its child appender.
        if (asyncAppenderBase != null && asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        if (delayingListAppender != null && delayingListAppender.isStarted()) {
            delayingListAppender.stop();
        }
        if (context != null) {
            // now valid because context is a ContextBase
//             context.stop();
        }
    }

    /**
     * Replaces the private {@code blockingQueue} field of an {@link AsyncAppenderBase}
     * instance using reflection.
     */
    private static void setBlockingQueue(AsyncAppenderBase<Integer> appender, BlockingQueue<Integer> newQueue) throws Exception {
        Field field = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        field.setAccessible(true);
        field.set(appender, newQueue);
    }

    @Test
    void initialRemainingCapacity_isQueueSize() {
        // The queue is empty right after start, therefore remaining capacity should equal the size we set.
        int remaining = asyncAppenderBase.getRemainingCapacity();
        assertEquals(SMALL_QUEUE_SIZE, remaining, "Remaining capacity should be equal to the configured queue size when the queue is empty");
    }

    @Test
    void remainingCapacity_decreasesAfterAppending() throws InterruptedException {
        // Queue one element. Because the attached appender deliberately sleeps, the element stays in the queue
        // long enough for us to inspect the capacity.
        asyncAppenderBase.doAppend(42);
        // Give the worker thread a tiny amount of time to place the event into the queue but not enough
        // for the delaying appender to finish processing it.
        // DelayingListAppender sleeps for 100 ms by default, so 30 ms is safe.
        Thread.sleep(30);
        int remaining = asyncAppenderBase.getRemainingCapacity();
        assertEquals(SMALL_QUEUE_SIZE - 1, remaining, "Remaining capacity should decrease by one after a single event is queued");
    }

    /**
     * Default queue (256) is empty after start → remaining capacity = 256.
     */
    @Test
    void defaultQueue_emptyRemainingCapacity_equalsFullSize() {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        // uses DEFAULT_QUEUE_SIZE = 256
        appender.start();
        assertEquals(DEFAULT_QUEUE_SIZE, appender.getRemainingCapacity(), "When the default queue is empty, remaining capacity should be 256");
        appender.stop();
    }

    /**
     * Queue filled with 56 elements → remaining capacity = 200.
     */
    @Test
    void defaultQueue_filledWith56Elements_remainingCapacity200() throws Exception {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        // creates a 256‑element queue
        appender.start();
        // Directly manipulate the internal queue to avoid race conditions with the worker thread.
        BlockingQueue<Integer> queue = getBlockingQueue(appender);
        for (int i = 0; i < 56; i++) {
            assertTrue(queue.offer(i), "Queue should accept element " + i);
        }
        assertEquals(200, appender.getRemainingCapacity(), "After enqueuing 56 elements, remaining capacity should be 200");
        appender.stop();
    }

    /**
     * Queue filled to its maximum capacity (256 elements) → remaining capacity = 0.
     */
    @Test
    void defaultQueue_full_remainingCapacityZero() throws Exception {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        appender.start();
        BlockingQueue<Integer> queue = getBlockingQueue(appender);
        for (int i = 0; i < DEFAULT_QUEUE_SIZE; i++) {
            assertTrue(queue.offer(i), "Queue should accept element " + i);
        }
        assertEquals(0, appender.getRemainingCapacity(), "When the queue is full, remaining capacity should be zero");
        appender.stop();
    }

    /**
     * Calling getRemainingCapacity() before start() → NPE because blockingQueue is null.
     */
    @Test
    void getRemainingCapacity_beforeStart_throwsNPE() {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        // No start() call → internal queue is still null.
        assertThrows(NullPointerException.class, appender::getRemainingCapacity, "Calling getRemainingCapacity() before start() should throw NullPointerException");
    }

    /**
     * Custom queue size 10, empty after start → remaining capacity = 10.
     */
    @Test
    void customQueueSize_10_empty_remainingCapacity10() {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        appender.setQueueSize(10);
        appender.start();
        assertEquals(10, appender.getRemainingCapacity(), "Custom queue size 10 should report remaining capacity 10 when empty");
        appender.stop();
    }

    /**
     * Custom queue size 10, manually enqueue 3 elements → remaining capacity = 7.
     */
    @Test
    void customQueueSize_10_threeElements_remainingCapacity7() throws Exception {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        appender.setQueueSize(10);
        appender.start();
        BlockingQueue<Integer> queue = getBlockingQueue(appender);
        for (int i = 0; i < 3; i++) {
            assertTrue(queue.offer(i), "Queue should accept element " + i);
        }
        assertEquals(7, appender.getRemainingCapacity(), "After enqueuing 3 elements into a size‑10 queue, remaining capacity should be 7");
        appender.stop();
    }

    /**
     * After stop() the queue is not cleared; capacity reflects the elements that were enqueued.
     */
    @Test
    void afterStop_queueNotCleared_remainingCapacityReflectsRemaining() throws Exception {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        appender.start();
        BlockingQueue<Integer> queue = getBlockingQueue(appender);
        for (int i = 0; i < 20; i++) {
            assertTrue(queue.offer(i), "Queue should accept element " + i);
        }
        // Stop the appender – the worker thread is terminated but the queue is left untouched.
        appender.stop();
        assertEquals(236, appender.getRemainingCapacity(), "After stopping, remaining capacity should still be 256‑20 = 236");
    }

    /**
     * neverBlock flag set to true does not affect remaining capacity.
     */
    @Test
    void neverBlockFlag_true_emptyQueue_capacityUnchanged() {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        appender.setNeverBlock(true);
        appender.start();
        assertEquals(DEFAULT_QUEUE_SIZE, appender.getRemainingCapacity(), "neverBlock flag should not change the reported capacity of an empty queue");
        appender.stop();
    }

    /**
     * Discarding threshold set to 100 does not affect remaining capacity.
     */
    @Test
    void discardingThreshold_setTo100_emptyQueue_capacityUnchanged() {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        appender.setDiscardingThreshold(100);
        appender.start();
        assertEquals(DEFAULT_QUEUE_SIZE, appender.getRemainingCapacity(), "Discarding threshold does not influence remaining capacity of an empty queue");
        appender.stop();
    }

    /**
     * Invalid queue size (0) should cause start() to throw IllegalArgumentException.
     */
    @Test
    void invalidQueueSize_zero_throwsIllegalArgumentException() {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        // illegal value
        appender.setQueueSize(0);
        assertThrows(IllegalArgumentException.class, appender::start, "Setting queue size to 0 should cause start() to throw IllegalArgumentException");
    }

    /**
     * Replacing the internal BlockingQueue with a mock that throws on remainingCapacity()
     * should propagate the exception.
     */
    @Test
    void customBlockingQueue_throwsOnRemainingCapacity_propagatesException() throws Exception {
        AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
        appender.setContext(new ContextBase());
        appender.start();
        // Create a mock BlockingQueue whose remainingCapacity() throws UnsupportedOperationException.
        @SuppressWarnings("unchecked")
        BlockingQueue<Integer> mockQueue = mock(BlockingQueue.class);
        when(mockQueue.remainingCapacity()).thenThrow(new UnsupportedOperationException("mocked"));
        // Replace the private field via reflection.
        setBlockingQueue(appender, mockQueue);
        // The exception should bubble up unchanged.
        assertThrows(UnsupportedOperationException.class, appender::getRemainingCapacity, "Exception from custom BlockingQueue.remainingCapacity() must be propagated");
        appender.stop();
    }

    /**
     * Retrieves the private {@code blockingQueue} field from an {@link AsyncAppenderBase}
     * instance using reflection.
     */
    @SuppressWarnings("unchecked")
    private static BlockingQueue<Integer> getBlockingQueue(AsyncAppenderBase<Integer> appender) throws Exception {
        Field field = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        field.setAccessible(true);
        return (BlockingQueue<Integer>) field.get(appender);
    }
}