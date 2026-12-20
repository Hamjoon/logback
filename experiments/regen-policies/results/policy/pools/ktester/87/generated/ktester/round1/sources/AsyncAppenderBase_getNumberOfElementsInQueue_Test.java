package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.stream.Stream;

class AsyncAppenderBase_getNumberOfElementsInQueue_Test {

    private AsyncAppenderBase<Integer> asyncAppender;

    private Context context;

    /**
     * Latch used by the {@link BlockingAppender} to pause the worker thread.
     */
    private CountDownLatch blockLatch;

    /**
     * Simple appender that does nothing – used only to satisfy AsyncAppenderBase.start().
     */
    private static class DummyAppender extends AppenderBase<Integer> {

        @Override
        protected void append(Integer eventObject) {
            // no‑op
        }
    }

    /**
     * Appender that blocks on every event until the latch is released.
     */
    private static class BlockingAppender extends AppenderBase<Integer> {

        private final CountDownLatch latch;

        BlockingAppender(CountDownLatch latch) {
            this.latch = latch;
        }

        @Override
        protected void append(Integer eventObject) {
            try {
                latch.await();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Sub‑class of {@link AsyncAppenderBase} that treats every event as discardable.
     */
    private static class DiscardableAsyncAppender extends AsyncAppenderBase<Integer> {

        @Override
        protected boolean isDiscardable(Integer eventObject) {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // Attach a dummy appender so that start() creates the queue.
        asyncAppender.addAppender(new DummyAppender());
        asyncAppender.start();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        if (asyncAppender != null && asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        if (blockLatch != null && blockLatch.getCount() > 0) {
            blockLatch.countDown();
        }
    }

    @Test
    @DisplayName("Queue size is zero immediately after start and before any events")
    void queueSizeIsZeroAfterStart() {
        Assertions.assertEquals(0, asyncAppender.getNumberOfElementsInQueue(), "Queue should be empty right after the appender is started");
    }

    @Test
    @DisplayName("Queue size reflects enqueued events when the worker thread is blocked")
    void queueSizeReflectsEnqueuedEventsWhenWorkerIsBlocked() throws Exception {
        blockLatch = new CountDownLatch(1);
        BlockingAppender blockingAppender = new BlockingAppender(blockLatch);
        blockingAppender.setContext(context);
        blockingAppender.setName("blocking");
        blockingAppender.start();
        asyncAppender.addAppender(blockingAppender);
        int eventsToEnqueue = 50;
        for (int i = 0; i < eventsToEnqueue; i++) {
            asyncAppender.doAppend(i);
        }
        TimeUnit.MILLISECONDS.sleep(10);
        int size = asyncAppender.getNumberOfElementsInQueue();
        Assertions.assertTrue(size >= eventsToEnqueue - 1, "Queue size should be >= " + (eventsToEnqueue - 1) + " but was " + size);
        blockLatch.countDown();
        TimeUnit.MILLISECONDS.sleep(50);
        Assertions.assertEquals(0, asyncAppender.getNumberOfElementsInQueue(), "Queue should be empty after the worker has been unblocked and processed remaining events");
    }

    /**
     * Retrieves the internal {@code blockingQueue} field via reflection.
     *
     * @return the queue used by the async appender
     */
    @SuppressWarnings("unchecked")
    private BlockingQueue<Integer> getInternalQueue() throws Exception {
        Field f = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        f.setAccessible(true);
        return (BlockingQueue<Integer>) f.get(asyncAppender);
    }

    @Test
    @DisplayName("Calling getNumberOfElementsInQueue() before start throws NPE")
    void preStartThrowsNPE() {
        AsyncAppenderBase<Integer> notStarted = new AsyncAppenderBase<>();
        Assertions.assertThrows(NullPointerException.class, notStarted::getNumberOfElementsInQueue, "Calling getNumberOfElementsInQueue() before start() should throw NPE");
    }

    @Test
    @DisplayName("Queue size after appending a single event")
    void sizeAfterSingleAppend() throws Exception {
        blockLatch = new CountDownLatch(1);
        asyncAppender.addAppender(new BlockingAppender(blockLatch));
        asyncAppender.doAppend(42);
        Assertions.assertEquals(1, asyncAppender.getNumberOfElementsInQueue(), "Queue should contain exactly one element after a single append");
        blockLatch.countDown();
    }

    @Test
    @DisplayName("Queue size after filling to default capacity (256)")
    void fillToDefaultCapacity() throws Exception {
        blockLatch = new CountDownLatch(1);
        asyncAppender.addAppender(new BlockingAppender(blockLatch));
        for (int i = 0; i < AsyncAppenderBase.DEFAULT_QUEUE_SIZE; i++) {
            asyncAppender.doAppend(i);
        }
        Assertions.assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, asyncAppender.getNumberOfElementsInQueue(), "Queue should be full (256 elements) after filling to default capacity");
        blockLatch.countDown();
    }

    @Test
    @DisplayName("Attempting to add beyond full capacity does not increase size")
    void addBeyondFullCapacity() throws Exception {
        blockLatch = new CountDownLatch(1);
        asyncAppender.addAppender(new BlockingAppender(blockLatch));
        for (int i = 0; i < AsyncAppenderBase.DEFAULT_QUEUE_SIZE; i++) {
            asyncAppender.doAppend(i);
        }
        CompletableFuture<Void> extra = CompletableFuture.runAsync(() -> asyncAppender.doAppend(999));
        TimeUnit.MILLISECONDS.sleep(20);
        Assertions.assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, asyncAppender.getNumberOfElementsInQueue(), "Queue size must stay at capacity (256) after trying to add an extra element");
        blockLatch.countDown();
        extra.get(1, TimeUnit.SECONDS);
    }

    @Test
    @DisplayName("Queue size after removing elements from a full queue")
    void sizeAfterPartialRemoval() throws Exception {
        blockLatch = new CountDownLatch(1);
        asyncAppender.addAppender(new BlockingAppender(blockLatch));
        for (int i = 0; i < AsyncAppenderBase.DEFAULT_QUEUE_SIZE; i++) {
            asyncAppender.doAppend(i);
        }
        BlockingQueue<Integer> q = getInternalQueue();
        for (int i = 0; i < 156; i++) {
            Assertions.assertNotNull(q.poll(), "Expected element to be present while removing");
        }
        Assertions.assertEquals(100, asyncAppender.getNumberOfElementsInQueue(), "Queue size should be 100 after removing 156 elements from a full queue");
        blockLatch.countDown();
    }

    @Test
    @DisplayName("Custom queue size (10) – partial fill")
    void customQueuePartialFill() throws Exception {
        asyncAppender.stop();
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        asyncAppender.setQueueSize(10);
        // ensure queue creation
        asyncAppender.addAppender(new DummyAppender());
        asyncAppender.start();
        blockLatch = new CountDownLatch(1);
        asyncAppender.addAppender(new BlockingAppender(blockLatch));
        for (int i = 0; i < 7; i++) {
            asyncAppender.doAppend(i);
        }
        Assertions.assertEquals(7, asyncAppender.getNumberOfElementsInQueue(), "Queue should report 7 after appending 7 events to a queue of size 10");
        blockLatch.countDown();
    }

    @Test
    @DisplayName("Custom queue size (5) – full capacity")
    void customQueueFullCapacity() throws Exception {
        asyncAppender.stop();
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        asyncAppender.setQueueSize(5);
        asyncAppender.addAppender(new DummyAppender());
        asyncAppender.start();
        blockLatch = new CountDownLatch(1);
        asyncAppender.addAppender(new BlockingAppender(blockLatch));
        for (int i = 0; i < 5; i++) {
            asyncAppender.doAppend(i);
        }
        Assertions.assertEquals(5, asyncAppender.getNumberOfElementsInQueue(), "Queue should be full (5) after appending 5 events");
        blockLatch.countDown();
    }

    @Test
    @DisplayName("Discarding threshold enforcement (queueSize=10, threshold=3)")
    void discardingThresholdEnforced() throws Exception {
        asyncAppender.stop();
        DiscardableAsyncAppender appender = new DiscardableAsyncAppender();
        appender.setContext(context);
        appender.setQueueSize(10);
        appender.setDiscardingThreshold(3);
        appender.addAppender(new DummyAppender());
        appender.start();
        for (int i = 0; i < 8; i++) {
            appender.doAppend(i);
        }
        TimeUnit.MILLISECONDS.sleep(20);
        int size = appender.getNumberOfElementsInQueue();
        Assertions.assertTrue(size <= 3, "Queue size must be <= discarding threshold (3) after appending 8 discardable events, but was " + size);
        appender.stop();
    }

    @Test
    @DisplayName("Never‑block mode – queue saturates at its capacity")
    void neverBlockModeSaturatesQueue() throws Exception {
        asyncAppender.stop();
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        asyncAppender.setQueueSize(4);
        asyncAppender.setNeverBlock(true);
        asyncAppender.addAppender(new DummyAppender());
        asyncAppender.start();
        for (int i = 0; i < 10; i++) {
            asyncAppender.doAppend(i);
        }
        TimeUnit.MILLISECONDS.sleep(20);
        Assertions.assertEquals(4, asyncAppender.getNumberOfElementsInQueue(), "Queue should be at its maximum capacity (4) in never‑block mode after 10 appends");
    }

    @Test
    @DisplayName("After stop – queue cleared")
    void queueClearedAfterStop() throws Exception {
        blockLatch = new CountDownLatch(1);
        asyncAppender.addAppender(new BlockingAppender(blockLatch));
        asyncAppender.doAppend(1);
        asyncAppender.doAppend(2);
        asyncAppender.doAppend(3);
        Assertions.assertEquals(3, asyncAppender.getNumberOfElementsInQueue(), "Queue should contain 3 elements before stop");
        asyncAppender.stop();
        Assertions.assertEquals(0, asyncAppender.getNumberOfElementsInQueue(), "Queue should be empty after the appender is stopped");
        blockLatch.countDown();
    }
}
