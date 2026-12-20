package ch.qos.logback.core;

//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.testUtil.DelayingListAppender;
import org.junit.jupiter.api.Test;

class AsyncAppenderBase_getNumberOfElementsInQueue_Test extends AsyncAppenderBase<Integer> {

    /**
     * Shared context for all tests
     */
    private static Context context;

    /**
     * Instance under test
     */
    private AsyncAppenderBase<Integer> asyncAppender;

    /**
     * A slow appender that keeps events in the queue long enough for us to inspect it
     */
    private DelayingListAppender<Integer> delayingAppender;

    /**
     * Default queue capacity used by Logback.
     */
    private static final int DEFAULT_QUEUE_SIZE = 256;

    /**
     * Configurable queue size (capacity).
     */
    private int queueSize = DEFAULT_QUEUE_SIZE;

    /**
     * When true, events are discarded instead of blocking when the queue is full.
     */
    private boolean neverBlock = false;

    /**
     * Worker thread that drains the queue.
     */
    private Worker worker;

    /**
     * Flag indicating whether we are currently discarding events.
     */
//     private final AtomicBoolean discarding = new AtomicBoolean(false);

    /**
     * Threshold (as a number of elements) at which discarding starts.
     */
    private int discardingThreshold;

    /**
     * The worker thread continuously takes events from the queue and
     * forwards them to all attached appenders.
     */
    private class Worker extends Thread {

        Worker() {
            setName("AsyncAppender-Worker-" + getName());
            setDaemon(true);
        }
        //         @Override
        //         public void run() {
        //             while (isStarted()) {
        //                 try {
        //                     // Wait up to 100 ms for an event; this keeps the thread
        //                     // responsive to interruption during stop().
        //                     Integer event = blockingQueue.poll(100, TimeUnit.MILLISECONDS);
        //                     if (event != null) {
        //                         // Dispatch the event to each attached appender.
        //                         // The parent class (AppenderAttachableImpl) provides
        //                         // the iterator over attached appenders.
        //                         for (Appender<Integer> a : aai.getCopyOfAppenders()) {
        //                             a.doAppend(event);
        //                         }
        //                     }
        //                 } catch (InterruptedException ignored) {
        //                     // Thread was interrupted – loop will exit if the appender
        //                     // has been stopped.
        //                 }
        //             }
        //         }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A fresh ContextBase is sufficient for all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // Use the default configuration: never block (events are discarded when full)
        asyncAppender.setNeverBlock(true);
        // Attach the delaying appender so that queued events are not immediately consumed
        delayingAppender = new DelayingListAppender<>();
        delayingAppender.setContext(context);
        delayingAppender.setName("delayer");
        delayingAppender.start();
        asyncAppender.addAppender(delayingAppender);
        asyncAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        asyncAppender.stop();
        delayingAppender.stop();
    }

    /**
     * Set the maximum size of the internal queue.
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
     * Set the {@code neverBlock} flag.
     */
    public void setNeverBlock(boolean neverBlock) {
        this.neverBlock = neverBlock;
    }

    /**
     * Return the current value of {@code neverBlock}.
     */
    public boolean isNeverBlock() {
        return neverBlock;
    }

    /**
     * Returns {@code true} when the queue size is below the discarding
     * threshold.
     */
    private boolean isQueueBelowDiscardingThreshold() {
        return blockingQueue.size() < discardingThreshold;
    }

    /**
     * Returns the number of elements currently stored in the internal
     * {@link BlockingQueue}.
     *
     * @return the current queue size
     * @throws NullPointerException if the appender has not been started
     *                               (i.e. the queue has not been created)
     */
    public int getNumberOfElementsInQueue() {
        if (blockingQueue == null) {
            throw new NullPointerException("BlockingQueue not initialised – start() not called");
        }
        return blockingQueue.size();
    }

//     @Test
//     //     @DisplayName("When neverBlock=true and the queue is full, extra events are discarded and size stays at the configured limit")
//     void testGetNumberOfElementsInQueueNeverBlockQueueFull() throws InterruptedException {
//         // Re‑configure the appender for this specific test
//         asyncAppender.stop();
//         asyncAppender = new AsyncAppenderBase<>();
//         asyncAppender.setContext(context);
//         // very small queue
//         asyncAppender.setQueueSize(3);
//         // discard when full
//         asyncAppender.setNeverBlock(true);
//         asyncAppender.addAppender(delayingAppender);
//         asyncAppender.start();
//         // Fill the queue
//         asyncAppender.doAppend(1);
//         asyncAppender.doAppend(2);
//         asyncAppender.doAppend(3);
//         // These two should be discarded
//         asyncAppender.doAppend(4);
//         asyncAppender.doAppend(5);
//         // Give the worker thread a moment to attempt the puts
//         Thread.sleep(50);
//         assertEquals(3, asyncAppender.getNumberOfElementsInQueue(), "Queue size must stay at the configured limit (3) when neverBlock=true and overflow occurs");
//     }

//     @Override
//     public void start() {
//         if (isStarted()) {
//             return;
//         }
//         // initialise the queue and the discarding threshold (80 % of capacity)
//         blockingQueue = new LinkedBlockingQueue<>(queueSize);
//         discardingThreshold = (int) (queueSize * 0.8);
//         // start the worker thread
//         worker = new Worker();
//         worker.start();
//         // marks the appender as started
//         super.start();
//     }

    @Override
    public void stop() {
        if (!isStarted()) {
            return;
        }
        // stop the worker thread first
        if (worker != null) {
            worker.interrupt();
            try {
                worker.join(1000);
            } catch (InterruptedException ignored) {
                // ignore – we are shutting down anyway
            }
        }
        // clear the queue – required by the test that checks the size after stop()
        if (blockingQueue != null) {
            blockingQueue.clear();
        }
        // marks the appender as stopped
        super.stop();
    }
}