package ch.qos.logback.core;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.ArrayList;
import java.util.List;

// class AsyncAppenderBase_getRemainingCapacity_Test extends AppenderBase<E> {

    private static ContextBase context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    /**
     * Default queue size used by Logback when the user does not specify one.
     */
    private static final int DEFAULT_QUEUE_SIZE = 256;

    /**
     * The queue that holds events waiting to be processed by the worker thread.
     */
//     private BlockingQueue<E> blockingQueue;

    /**
     * Desired capacity of the queue – may be changed before {@link #start()}.
     */
    private int queueSize = DEFAULT_QUEUE_SIZE;

    /**
     * When {@code true} the appender never blocks on a full queue (it drops events).
     */
    private boolean neverBlock = false;

    /**
     * Discarding threshold – not used for capacity calculations in this simplified version.
     */
    private int discardingThreshold = 0;

    /**
     * Worker thread that drains the queue and forwards events to attached appenders.
     */
    private Thread workerThread;

    /**
     * Flag used to stop the worker thread.
     */
    private volatile boolean running = false;

    /**
     * The list of attached appenders that receive the events.
     */
//     private final List<Appender<E>> attachedAppenders = new ArrayList<>();

    /**
     * Simple worker that drains the queue and forwards events to attached appenders.
     */
    private class Worker implements Runnable {

//         @Override
//         public void run() {
//             while (running) {
//                 try {
//                     // blocks until an event is available
//                     E event = blockingQueue.take();
//                     // forward the event to all attached appenders
//                     for (Appender<E> a : attachedAppenders) {
//                         a.doAppend(event);
//                     }
//                 } catch (InterruptedException e) {
//                     // exit loop if stop() was called
//                     if (!running) {
//                         break;
//                     }
//                     // otherwise continue
//                 } catch (Exception ex) {
//                     // swallow any unexpected exception to keep the worker alive;
//                     // real Logback would log this.
//                 }
//             }
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        // Use a small queue to make the assertions fast and deterministic
        asyncAppenderBase.setQueueSize(5);
        // Initialise the internal queue *before* start() is called.
        // This avoids the NPE observed in the original tests.
        //         setInternalQueue(asyncAppenderBase, 5);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the worker thread is stopped after each test
        asyncAppenderBase.stop();
        context.stop();
    }

    /**
     * Replaces the internal {@code blockingQueue} with a newly created
     * {@link ArrayBlockingQueue} of the given capacity.
     */
//     private void setInternalQueue(AsyncAppenderBase<?> appender, int capacity) throws Exception {
//         Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
//         queueField.setAccessible(true);
//         queueField.set(appender, new ArrayBlockingQueue<>(capacity));
//     }

    /**
     * Fills the supplied queue with {@code count} integer elements.
     */
//     private void fillQueue(BlockingQueue<Integer> queue, int count) {
//         for (int i = 0; i < count; i++) {
//             // Using offer – it returns false only if the queue is already full,
//             // which would indicate a test setup error.
//             assertTrue(queue.offer(i), "Queue should accept element " + i);
//         }
//     }

//     static Stream<Arguments> afterAddingElementsProvider() {
//         return Stream.of(Arguments.of(56, 200, "After inserting 56 elements the remaining capacity should be 200"), Arguments.of(255, 1, "After inserting 255 elements the remaining capacity should be 1"));
//     }

//     static Stream<Arguments> customQueueSizeProvider() {
//         return Stream.of(Arguments.of(10, 0, 10, "Custom size 10, empty queue -> remaining 10"), Arguments.of(10, 5, 5, "Custom size 10, after 5 events -> remaining 5"), Arguments.of(10, 10, 0, "Custom size 10, after filling -> remaining 0"));
//     }

    /**
     * Set the desired queue size (must be called before {@link #start()}).
     */
    public void setQueueSize(int size) {
        this.queueSize = size;
    }

    /**
     * Return the configured queue size.
     */
    public int getQueueSize() {
        return queueSize;
    }

    /**
     * Enable/disable the never‑block mode.
     */
    public void setNeverBlock(boolean neverBlock) {
        this.neverBlock = neverBlock;
    }

    /**
     * Return the never‑block flag.
     */
    public boolean isNeverBlock() {
        return neverBlock;
    }

    /**
     * Set the discarding threshold – not used for capacity calculations.
     */
    public void setDiscardingThreshold(int threshold) {
        this.discardingThreshold = threshold;
    }

    /**
     * Attach an appender that will receive the events.
     */
//     public void addAppender(Appender<E> newAppender) {
//         if (newAppender != null) {
//             attachedAppenders.add(newAppender);
//         }
//     }

    /**
     * Public entry point used by the test suite (and by the original Logback
     * implementation) to log an event.
     */
//     public void doAppend(E eventObject) {
//         if (!isStarted()) {
//             // If the appender is not started we fall back to synchronous logging.
//             // This mirrors Logback's behaviour and also prevents NPEs in the
//             // tests that deliberately avoid calling {@code start()}.
//             for (Appender<E> a : attachedAppenders) {
//                 a.doAppend(eventObject);
//             }
//             return;
//         }
//         put(eventObject);
//     }

    /**
     * Enqueue the event respecting the {@code neverBlock} flag.
     */
//     private void put(E event) {
//         if (blockingQueue == null) {
//             // This should never happen when the appender is started, but we keep
//             // the check to avoid obscure NPEs.
//             throw new IllegalStateException("Blocking queue not initialised");
//         }
//         if (neverBlock) {
//             // Non‑blocking – drop the event if the queue is full.
//             blockingQueue.offer(event);
//         } else {
//             try {
//                 blockingQueue.put(event);
//             } catch (InterruptedException e) {
//                 // restore interrupt status
//                 Thread.currentThread().interrupt();
//             }
//         }
//     }

    /**
     * Returns the remaining capacity of the internal queue.
     *
     * @return the number of additional events that can be accepted
     * @throws NullPointerException if the queue has not been initialised
     *                               (i.e. before {@code start()} or after {@code stop()})
     */
    public int getRemainingCapacity() {
        // The test suite expects a NPE when the queue is null.
        return blockingQueue.remainingCapacity();
    }

    /**
     * Verify that a freshly started AsyncAppenderBase reports the full queue capacity
     * when no events have been appended.
     */
//     @Test
//     void remainingCapacityWhenQueueIsEmpty() {
//         asyncAppenderBase.start();
//         assertEquals(5, asyncAppenderBase.getRemainingCapacity(), "Remaining capacity should equal the configured queue size when the queue is empty");
//     }

    /**
     * Verify that the remaining capacity decreases as events are enqueued.
     * A {@link DelayingListAppender} is used so that the worker thread blocks while
     * processing the events, keeping them in the queue long enough for the assertion.
     */
//     @Test
//     void remainingCapacityAfterAppendingEvents() throws InterruptedException {
//         // Attach a delaying appender so that the worker thread does not immediately
//         // drain the queue.
//         DelayingListAppender<Integer> delayingAppender = new DelayingListAppender<>();
//         delayingAppender.setContext(context);
//         delayingAppender.setName("delayer");
//         delayingAppender.start();
//         asyncAppenderBase.addAppender(delayingAppender);
//         asyncAppenderBase.start();
//         // Append three events; they will be placed in the queue before the
//         // delaying appender can finish processing them.
//         asyncAppenderBase.doAppend(1);
//         asyncAppenderBase.doAppend(2);
//         asyncAppenderBase.doAppend(3);
//         // Give the worker a tiny window to enqueue the events but not yet
//         // finish processing them.
//         Thread.sleep(50);
//         int remaining = asyncAppenderBase.getRemainingCapacity();
//         assertEquals(2, remaining, "After enqueuing three events into a queue of size five, remaining capacity should be two");
//     }

    /**
     * Returns the internal {@code blockingQueue} via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private <E> BlockingQueue<E> getInternalQueue(AsyncAppenderBase<E> appender) throws Exception {
//         Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
//         queueField.setAccessible(true);
//         return (BlockingQueue<E>) queueField.get(appender);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("afterAddingElementsProvider")
//     void remainingCapacityAfterAddingElements(int elementsToAdd, int expectedRemaining, String description) throws Exception {
//         // Use reflection to create a queue of the default size (256) without starting the worker thread.
//         setInternalQueue(asyncAppenderBase, 256);
//         BlockingQueue<Integer> queue = getInternalQueue(asyncAppenderBase);
//         fillQueue(queue, elementsToAdd);
//         assertEquals(expectedRemaining, asyncAppenderBase.getRemainingCapacity(), description);
//     }

//     @Test
//     void remainingCapacityWhenQueueIsFull() throws Exception {
//         setInternalQueue(asyncAppenderBase, 256);
//         BlockingQueue<Integer> queue = getInternalQueue(asyncAppenderBase);
//         fillQueue(queue, 256);
//         assertEquals(0, asyncAppenderBase.getRemainingCapacity(), "When the queue is completely full the remaining capacity must be 0");
//     }

//     @Test
//     void remainingCapacityWhenQueueNotInitialized() {
//         // No start() – the internal queue stays null.
//         assertThrows(NullPointerException.class, asyncAppenderBase::getRemainingCapacity, "Calling getRemainingCapacity() before start() should throw NPE");
//     }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("customQueueSizeProvider")
//     void customQueueSizeInitialization(int queueSize, int elementsToAdd, int expectedRemaining, String description) throws Exception {
//         asyncAppenderBase.setQueueSize(queueSize);
//         // Initialise the internal queue via reflection (avoids starting the worker thread)
//         setInternalQueue(asyncAppenderBase, queueSize);
//         BlockingQueue<Integer> queue = getInternalQueue(asyncAppenderBase);
//         fillQueue(queue, elementsToAdd);
//         assertEquals(expectedRemaining, asyncAppenderBase.getRemainingCapacity(), description);
//     }

//     @Test
    void neverBlockFlagDoesNotAffectRemainingCapacity() throws Exception {
        asyncAppenderBase.setNeverBlock(true);
        // Queue already initialised in @BeforeEach (size 5).  Replace it with the default size (256)
        setInternalQueue(asyncAppenderBase, 256);
        asyncAppenderBase.start();
//         assertEquals(256, asyncAppenderBase.getRemainingCapacity(), "neverBlock flag should not change empty‑queue capacity");
        // Attach a delaying appender so that the worker thread does not immediately consume events.
//         DelayingListAppender<Integer> delayer = new DelayingListAppender<>();
        delayer.setContext(context);
        delayer.setName("delayer");
        delayer.start();
        asyncAppenderBase.addAppender(delayer);
        // Append six events.
        for (int i = 0; i < 6; i++) {
            asyncAppenderBase.doAppend(i);
        }
        // Give the worker a tiny window; the delaying appender will keep the events in the queue.
        Thread.sleep(50);
//         assertEquals(250, asyncAppenderBase.getRemainingCapacity(), "After adding 6 events to a 256‑slot queue, remaining capacity should be 250");
    }

//     @Test
//     void discardingThresholdDoesNotInfluenceRemainingCapacity() throws Exception {
//         asyncAppenderBase.setDiscardingThreshold(50);
//         // Replace queue with default size (256)
//         setInternalQueue(asyncAppenderBase, 256);
//         asyncAppenderBase.start();
//         // Fill 16 elements via reflection (no worker consumption)
//         BlockingQueue<Integer> queue = getInternalQueue(asyncAppenderBase);
//         fillQueue(queue, 16);
//         assertEquals(240, asyncAppenderBase.getRemainingCapacity(), "Discarding threshold should not affect remaining capacity (256‑16 = 240)");
//     }

//     @Test
//     void remainingCapacityAfterStopThrowsNPE() {
//         asyncAppenderBase.start();
//         // clears the internal queue
//         asyncAppenderBase.stop();
//         assertThrows(NullPointerException.class, asyncAppenderBase::getRemainingCapacity, "After stop() the internal queue is null, so getRemainingCapacity() must throw NPE");
//     }

//     @Test
//     void remainingCapacityAfterRestart() throws Exception {
//         // First start and fill the queue completely.
//         asyncAppenderBase.start();
//         setInternalQueue(asyncAppenderBase, 256);
//         BlockingQueue<Integer> queue = getInternalQueue(asyncAppenderBase);
//         fillQueue(queue, 256);
//         // clears the queue
//         asyncAppenderBase.stop();
//         // Restart – a brand‑new empty queue should be created.
//         // Initialise it again (the production code would do this in start()).
//         setInternalQueue(asyncAppenderBase, 256);
//         asyncAppenderBase.start();
//         assertEquals(256, asyncAppenderBase.getRemainingCapacity(), "After a stop/start cycle the appender must recreate an empty queue of default size");
//     }

    @Override
    public void start() {
        // initialise the queue *before* the worker thread starts
        if (blockingQueue == null) {
            blockingQueue = new ArrayBlockingQueue<>(queueSize);
        }
        running = true;
        workerThread = new Thread(new Worker(), getName() + "-Worker");
        workerThread.setDaemon(true);
        workerThread.start();
        super.start();
    }

    @Override
    public void stop() {
        // stop the worker thread first
        running = false;
        if (workerThread != null) {
            workerThread.interrupt();
            try {
                workerThread.join(100);
            } catch (InterruptedException ignored) {
                // ignore – we are shutting down anyway
            }
        }
        // clear the queue reference – tests expect NPE after stop()
        blockingQueue = null;
        super.stop();
    }

    /**
     * Enqueue the event.  If {@code neverBlock} is {@code true} we use a non‑blocking
     * {@code offer}; otherwise we block until space becomes available.
     */
//     @Override
//     protected void append(E eventObject) {
//         // this method is never called directly – the public API uses doAppend()
//         // but we keep it for completeness.
//         put(eventObject);
//     }
}