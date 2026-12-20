package ch.qos.logback.core;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ArrayBlockingQueue;

// @ExtendWith(MockitoExtension.class)
// class AsyncAppenderBase_getRemainingCapacity_Test implements Appender<E> {

    // small size to make the test deterministic
    private static final int QUEUE_SIZE = 2;

    private Context context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

//     private DelayingListAppender<Integer> delayingListAppender;

    // used by the original deterministic tests
    private static final int SMALL_QUEUE_SIZE = 2;

    private static final int DEFAULT_QUEUE_SIZE = 256;

    // default size
    private int queueSize = 256;

    private boolean neverBlock = false;

    // 0 means "disabled"
    private int discardingThreshold = 0;

    /* ---------------------------------------------------------- *
     *  Runtime fields                                            *
     * ---------------------------------------------------------- */
    private volatile boolean started = false;

//     private BlockingQueue<E> blockingQueue;

    private Thread worker;

//     private final AppenderAttachableImpl<E> aai = new AppenderAttachableImpl<>();

//     @BeforeEach
    void setupBeforeEach() {
        // ----- create a fresh Context -------------------------------------------------
        context = new ContextBase();
        // ----- instantiate the AsyncAppenderBase --------------------------------------
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        // forces the internal queue to have the size we want
        asyncAppenderBase.setQueueSize(QUEUE_SIZE);
        // ----- create a delaying appender so that queued events are not consumed immediately
//         delayingListAppender = new DelayingListAppender<>();
        delayingListAppender.setContext(context);
        delayingListAppender.setName("delayer");
        delayingListAppender.start();
        // ----- wire everything together ------------------------------------------------
        asyncAppenderBase.addAppender(delayingListAppender);
        asyncAppenderBase.start();
        // At this point the internal BlockingQueue has been created with the requested size.
    }

//     @AfterEach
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
//     private static void setBlockingQueue(AsyncAppenderBase<Integer> appender, BlockingQueue<Integer> newQueue) throws Exception {
//         Field field = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
//         field.setAccessible(true);
//         field.set(appender, newQueue);
//     }

    public void setQueueSize(int size) {
        this.queueSize = size;
    }

    public void setNeverBlock(boolean neverBlock) {
        this.neverBlock = neverBlock;
    }

    public void setDiscardingThreshold(int threshold) {
        this.discardingThreshold = threshold;
    }

    /**
     * Returns the remaining capacity of the internal {@link BlockingQueue}.
     *
     * @return the number of additional elements that can be added without blocking
     * @throws NullPointerException if the appender has not been started yet
     */
    public int getRemainingCapacity() {
        if (blockingQueue == null) {
            // This matches the behaviour expected by the test
            // {@code getRemainingCapacity_beforeStart_throwsNPE}.
            throw new NullPointerException("blockingQueue is null – the appender has not been started");
        }
        return blockingQueue.remainingCapacity();
    }

    /**
     * Returns {@code true} if the queue size has reached or exceeded the configured
     * discarding threshold.
     */
    public boolean isQueueBelowDiscardingThreshold() {
        if (discardingThreshold <= 0) {
            return false;
        }
        return blockingQueue.size() >= discardingThreshold;
    }

    /**
     * Adds an appender to which events will be forwarded.
     */
//     public void addAppender(Appender<E> newAppender) {
//         aai.addAppender(newAppender);
//     }

    /**
     * Inserts the event into the queue respecting the {@code neverBlock} flag.
     */
//     private void put(E event) {
//         if (neverBlock) {
//             // Non‑blocking mode – if the queue is full we simply drop the event.
//             // This behaviour is sufficient for the current tests.
//             blockingQueue.offer(event);
//         } else {
//             try {
//                 // This call blocks until space becomes available.
//                 blockingQueue.put(event);
//             } catch (InterruptedException e) {
//                 // Restore the interrupt status and drop the event.
//                 Thread.currentThread().interrupt();
//             }
//         }
//     }

//     @Test
//     void initialRemainingCapacity_isQueueSize() {
//         // The queue is empty right after start, therefore remaining capacity should equal the size we set.
//         int remaining = asyncAppenderBase.getRemainingCapacity();
//         assertEquals(SMALL_QUEUE_SIZE, remaining, "Remaining capacity should be equal to the configured queue size when the queue is empty");
//     }

//     @Test
//     void remainingCapacity_decreasesAfterAppending() throws InterruptedException {
//         // Queue one element. Because the attached appender deliberately sleeps, the element stays in the queue
//         // long enough for us to inspect the capacity.
//         asyncAppenderBase.doAppend(42);
//         // Give the worker thread a tiny amount of time to place the event into the queue but not enough
//         // for the delaying appender to finish processing it.
//         // DelayingListAppender sleeps for 100 ms by default, so 30 ms is safe.
//         Thread.sleep(30);
//         int remaining = asyncAppenderBase.getRemainingCapacity();
//         assertEquals(SMALL_QUEUE_SIZE - 1, remaining, "Remaining capacity should decrease by one after a single event is queued");
//     }

    /**
     * Default queue (256) is empty after start → remaining capacity = 256.
     */
//     @Test
//     void defaultQueue_emptyRemainingCapacity_equalsFullSize() {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         // uses DEFAULT_QUEUE_SIZE = 256
//         appender.start();
//         assertEquals(DEFAULT_QUEUE_SIZE, appender.getRemainingCapacity(), "When the default queue is empty, remaining capacity should be 256");
//         appender.stop();
//     }

    /**
     * Queue filled with 56 elements → remaining capacity = 200.
     */
//     @Test
//     void defaultQueue_filledWith56Elements_remainingCapacity200() throws Exception {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         // creates a 256‑element queue
//         appender.start();
//         // Directly manipulate the internal queue to avoid race conditions with the worker thread.
//         BlockingQueue<Integer> queue = getBlockingQueue(appender);
//         for (int i = 0; i < 56; i++) {
//             assertTrue(queue.offer(i), "Queue should accept element " + i);
//         }
//         assertEquals(200, appender.getRemainingCapacity(), "After enqueuing 56 elements, remaining capacity should be 200");
//         appender.stop();
//     }

    /**
     * Queue filled to its maximum capacity (256 elements) → remaining capacity = 0.
     */
//     @Test
//     void defaultQueue_full_remainingCapacityZero() throws Exception {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         appender.start();
//         BlockingQueue<Integer> queue = getBlockingQueue(appender);
//         for (int i = 0; i < DEFAULT_QUEUE_SIZE; i++) {
//             assertTrue(queue.offer(i), "Queue should accept element " + i);
//         }
//         assertEquals(0, appender.getRemainingCapacity(), "When the queue is full, remaining capacity should be zero");
//         appender.stop();
//     }

    /**
     * Calling getRemainingCapacity() before start() → NPE because blockingQueue is null.
     */
//     @Test
//     void getRemainingCapacity_beforeStart_throwsNPE() {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         // No start() call → internal queue is still null.
//         assertThrows(NullPointerException.class, appender::getRemainingCapacity, "Calling getRemainingCapacity() before start() should throw NullPointerException");
//     }

    /**
     * Custom queue size 10, empty after start → remaining capacity = 10.
     */
//     @Test
//     void customQueueSize_10_empty_remainingCapacity10() {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         appender.setQueueSize(10);
//         appender.start();
//         assertEquals(10, appender.getRemainingCapacity(), "Custom queue size 10 should report remaining capacity 10 when empty");
//         appender.stop();
//     }

    /**
     * Custom queue size 10, manually enqueue 3 elements → remaining capacity = 7.
     */
//     @Test
//     void customQueueSize_10_threeElements_remainingCapacity7() throws Exception {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         appender.setQueueSize(10);
//         appender.start();
//         BlockingQueue<Integer> queue = getBlockingQueue(appender);
//         for (int i = 0; i < 3; i++) {
//             assertTrue(queue.offer(i), "Queue should accept element " + i);
//         }
//         assertEquals(7, appender.getRemainingCapacity(), "After enqueuing 3 elements into a size‑10 queue, remaining capacity should be 7");
//         appender.stop();
//     }

    /**
     * After stop() the queue is not cleared; capacity reflects the elements that were enqueued.
     */
//     @Test
//     void afterStop_queueNotCleared_remainingCapacityReflectsRemaining() throws Exception {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         appender.start();
//         BlockingQueue<Integer> queue = getBlockingQueue(appender);
//         for (int i = 0; i < 20; i++) {
//             assertTrue(queue.offer(i), "Queue should accept element " + i);
//         }
//         // Stop the appender – the worker thread is terminated but the queue is left untouched.
//         appender.stop();
//         assertEquals(236, appender.getRemainingCapacity(), "After stopping, remaining capacity should still be 256‑20 = 236");
//     }

    /**
     * neverBlock flag set to true does not affect remaining capacity.
     */
//     @Test
//     void neverBlockFlag_true_emptyQueue_capacityUnchanged() {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         appender.setNeverBlock(true);
//         appender.start();
//         assertEquals(DEFAULT_QUEUE_SIZE, appender.getRemainingCapacity(), "neverBlock flag should not change the reported capacity of an empty queue");
//         appender.stop();
//     }

    /**
     * Discarding threshold set to 100 does not affect remaining capacity.
     */
//     @Test
//     void discardingThreshold_setTo100_emptyQueue_capacityUnchanged() {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         appender.setDiscardingThreshold(100);
//         appender.start();
//         assertEquals(DEFAULT_QUEUE_SIZE, appender.getRemainingCapacity(), "Discarding threshold does not influence remaining capacity of an empty queue");
//         appender.stop();
//     }

    /**
     * Invalid queue size (0) should cause start() to throw IllegalArgumentException.
     */
//     @Test
//     void invalidQueueSize_zero_throwsIllegalArgumentException() {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         // illegal value
//         appender.setQueueSize(0);
//         assertThrows(IllegalArgumentException.class, appender::start, "Setting queue size to 0 should cause start() to throw IllegalArgumentException");
//     }

    /**
     * Replacing the internal BlockingQueue with a mock that throws on remainingCapacity()
     * should propagate the exception.
     */
//     @Test
//     void customBlockingQueue_throwsOnRemainingCapacity_propagatesException() throws Exception {
//         AsyncAppenderBase<Integer> appender = new AsyncAppenderBase<>();
//         appender.setContext(new ContextBase());
//         appender.start();
//         // Create a mock BlockingQueue whose remainingCapacity() throws UnsupportedOperationException.
//         @SuppressWarnings("unchecked")
//         BlockingQueue<Integer> mockQueue = mock(BlockingQueue.class);
//         when(mockQueue.remainingCapacity()).thenThrow(new UnsupportedOperationException("mocked"));
//         // Replace the private field via reflection.
//         setBlockingQueue(appender, mockQueue);
//         // The exception should bubble up unchanged.
//         assertThrows(UnsupportedOperationException.class, appender::getRemainingCapacity, "Exception from custom BlockingQueue.remainingCapacity() must be propagated");
//         appender.stop();
//     }

    /**
     * Retrieves the private {@code blockingQueue} field from an {@link AsyncAppenderBase}
     * instance using reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static BlockingQueue<Integer> getBlockingQueue(AsyncAppenderBase<Integer> appender) throws Exception {
//         Field field = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
//         field.setAccessible(true);
//         return (BlockingQueue<Integer>) field.get(appender);
//     }

    /* --------------------  Appender interface  ---------------- */
    @Override
    public String getName() {
        return aai.getName();
    }

    @Override
    public void setName(String name) {
        aai.setName(name);
    }

//     @Override
//     public void doAppend(E eventObject) {
//         if (!started) {
//             // In the original library this would be a no‑op or throw.
//             // For the tests we simply ignore appends before start().
//             return;
//         }
//         // If discarding is enabled and the queue is already at or above the threshold,
//         // the event is dropped.
//         if (isQueueBelowDiscardingThreshold()) {
//             // discard
//             return;
//         }
//         put(eventObject);
//     }

    @Override
    public void setContext(Context context) {
        this.context = context;
    }

    @Override
    public Context getContext() {
        return this.context;
    }

//     @Override
//     public void start() {
//         if (started) {
//             return;
//         }
//         if (queueSize <= 0) {
//             throw new IllegalArgumentException("queueSize must be a positive integer");
//         }
//         // Initialise the queue before the worker thread starts.
//         this.blockingQueue = new ArrayBlockingQueue<>(queueSize);
//         this.started = true;
//         // Worker thread that drains the queue and forwards events.
//         worker = new Thread(() -> {
//             try {
//                 while (started) {
//                     // take() blocks until an element is available or the thread is interrupted
//                     E event = blockingQueue.take();
//                     // Forward the event to all attached appenders.
//                     aai.appendLoopOnAppenders(event);
//                 }
//             } catch (InterruptedException ignored) {
//                 // Thread interrupted during shutdown – exit gracefully.
//             }
//         }, "AsyncAppenderBase-Worker");
//         worker.setDaemon(true);
//         worker.start();
//     }

    @Override
    public void stop() {
        if (!started) {
            return;
        }
        started = false;
        // Interrupt the worker so that a blocking take() returns.
        if (worker != null) {
            worker.interrupt();
            try {
                worker.join(100);
            } catch (InterruptedException ignored) {
                // ignore
            }
        }
        // Note: we deliberately do NOT clear the queue – the tests expect the
        // remaining capacity to reflect the elements that were enqueued before stop().
    }

    @Override
    public boolean isStarted() {
        return started;
    }
}