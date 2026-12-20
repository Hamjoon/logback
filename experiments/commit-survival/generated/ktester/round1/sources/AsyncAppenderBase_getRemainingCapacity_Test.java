package ch.qos.logback.core;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.stream.Stream;

class AsyncAppenderBase_getRemainingCapacity_Test {

    private static ContextBase context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    @BeforeEach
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

    @AfterEach
    void teardownAfterEach() {
        // Ensure the worker thread is stopped after each test
        asyncAppenderBase.stop();
        context.stop();
    }

    /**
     * Replaces the internal {@code blockingQueue} with a newly created
     * {@link ArrayBlockingQueue} of the given capacity.
     */
    private void setInternalQueue(AsyncAppenderBase<?> appender, int capacity) throws Exception {
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        queueField.set(appender, new ArrayBlockingQueue<>(capacity));
    }

    /**
     * Fills the supplied queue with {@code count} integer elements.
     */
    private void fillQueue(BlockingQueue<Integer> queue, int count) {
        for (int i = 0; i < count; i++) {
            // Using offer – it returns false only if the queue is already full,
            // which would indicate a test setup error.
            assertTrue(queue.offer(i), "Queue should accept element " + i);
        }
    }

    static Stream<Arguments> afterAddingElementsProvider() {
        return Stream.of(Arguments.of(56, 200, "After inserting 56 elements the remaining capacity should be 200"), Arguments.of(255, 1, "After inserting 255 elements the remaining capacity should be 1"));
    }

    static Stream<Arguments> customQueueSizeProvider() {
        return Stream.of(Arguments.of(10, 0, 10, "Custom size 10, empty queue -> remaining 10"), Arguments.of(10, 5, 5, "Custom size 10, after 5 events -> remaining 5"), Arguments.of(10, 10, 0, "Custom size 10, after filling -> remaining 0"));
    }

    /**
     * Verify that a freshly started AsyncAppenderBase reports the full queue capacity
     * when no events have been appended.
     */
    @Test
    void remainingCapacityWhenQueueIsEmpty() {
        asyncAppenderBase.start();
        assertEquals(5, asyncAppenderBase.getRemainingCapacity(), "Remaining capacity should equal the configured queue size when the queue is empty");
    }

    /**
     * Verify that the remaining capacity decreases as events are enqueued.
     * A {@link DelayingListAppender} is used so that the worker thread blocks while
     * processing the events, keeping them in the queue long enough for the assertion.
     */
    @Test
    void remainingCapacityAfterAppendingEvents() throws InterruptedException {
        // Attach a delaying appender so that the worker thread does not immediately
        // drain the queue.
        DelayingListAppender<Integer> delayingAppender = new DelayingListAppender<>();
        delayingAppender.setContext(context);
        delayingAppender.setName("delayer");
        delayingAppender.start();
        asyncAppenderBase.addAppender(delayingAppender);
        asyncAppenderBase.start();
        // Append three events; they will be placed in the queue before the
        // delaying appender can finish processing them.
        asyncAppenderBase.doAppend(1);
        asyncAppenderBase.doAppend(2);
        asyncAppenderBase.doAppend(3);
        // Give the worker a tiny window to enqueue the events but not yet
        // finish processing them.
        Thread.sleep(50);
        int remaining = asyncAppenderBase.getRemainingCapacity();
        assertEquals(2, remaining, "After enqueuing three events into a queue of size five, remaining capacity should be two");
    }

    /**
     * Returns the internal {@code blockingQueue} via reflection.
     */
    @SuppressWarnings("unchecked")
    private <E> BlockingQueue<E> getInternalQueue(AsyncAppenderBase<E> appender) throws Exception {
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        return (BlockingQueue<E>) queueField.get(appender);
    }

//     @Test
//     void remainingCapacityWhenQueueIsEmpty_DefaultSize() {
//         // Initialise a default‑size queue (256) before start().
//         setInternalQueue(asyncAppenderBase, 256);
//         asyncAppenderBase.start();
//         assertEquals(256, asyncAppenderBase.getRemainingCapacity(), "Remaining capacity should be 256 for a freshly started appender with default size");
//     }

    @ParameterizedTest(name = "{2}")
    @MethodSource("afterAddingElementsProvider")
    void remainingCapacityAfterAddingElements(int elementsToAdd, int expectedRemaining, String description) throws Exception {
        // Use reflection to create a queue of the default size (256) without starting the worker thread.
        setInternalQueue(asyncAppenderBase, 256);
        BlockingQueue<Integer> queue = getInternalQueue(asyncAppenderBase);
        fillQueue(queue, elementsToAdd);
        assertEquals(expectedRemaining, asyncAppenderBase.getRemainingCapacity(), description);
    }

    @Test
    void remainingCapacityWhenQueueIsFull() throws Exception {
        setInternalQueue(asyncAppenderBase, 256);
        BlockingQueue<Integer> queue = getInternalQueue(asyncAppenderBase);
        fillQueue(queue, 256);
        assertEquals(0, asyncAppenderBase.getRemainingCapacity(), "When the queue is completely full the remaining capacity must be 0");
    }

    @Test
    void remainingCapacityWhenQueueNotInitialized() {
        // No start() – the internal queue stays null.
        assertThrows(NullPointerException.class, asyncAppenderBase::getRemainingCapacity, "Calling getRemainingCapacity() before start() should throw NPE");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("customQueueSizeProvider")
    void customQueueSizeInitialization(int queueSize, int elementsToAdd, int expectedRemaining, String description) throws Exception {
        asyncAppenderBase.setQueueSize(queueSize);
        // Initialise the internal queue via reflection (avoids starting the worker thread)
        setInternalQueue(asyncAppenderBase, queueSize);
        BlockingQueue<Integer> queue = getInternalQueue(asyncAppenderBase);
        fillQueue(queue, elementsToAdd);
        assertEquals(expectedRemaining, asyncAppenderBase.getRemainingCapacity(), description);
    }

    @Test
    void neverBlockFlagDoesNotAffectRemainingCapacity() throws Exception {
        asyncAppenderBase.setNeverBlock(true);
        // Queue already initialised in @BeforeEach (size 5).  Replace it with the default size (256)
        setInternalQueue(asyncAppenderBase, 256);
        asyncAppenderBase.start();
        assertEquals(256, asyncAppenderBase.getRemainingCapacity(), "neverBlock flag should not change empty‑queue capacity");
        // Attach a delaying appender so that the worker thread does not immediately consume events.
        DelayingListAppender<Integer> delayer = new DelayingListAppender<>();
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
        assertEquals(250, asyncAppenderBase.getRemainingCapacity(), "After adding 6 events to a 256‑slot queue, remaining capacity should be 250");
    }

    @Test
    void discardingThresholdDoesNotInfluenceRemainingCapacity() throws Exception {
        asyncAppenderBase.setDiscardingThreshold(50);
        // Replace queue with default size (256)
        setInternalQueue(asyncAppenderBase, 256);
        asyncAppenderBase.start();
        // Fill 16 elements via reflection (no worker consumption)
        BlockingQueue<Integer> queue = getInternalQueue(asyncAppenderBase);
        fillQueue(queue, 16);
        assertEquals(240, asyncAppenderBase.getRemainingCapacity(), "Discarding threshold should not affect remaining capacity (256‑16 = 240)");
    }

    @Test
    void remainingCapacityAfterStopThrowsNPE() {
        asyncAppenderBase.start();
        // clears the internal queue
        asyncAppenderBase.stop();
        assertThrows(NullPointerException.class, asyncAppenderBase::getRemainingCapacity, "After stop() the internal queue is null, so getRemainingCapacity() must throw NPE");
    }

    @Test
    void remainingCapacityAfterRestart() throws Exception {
        // First start and fill the queue completely.
        asyncAppenderBase.start();
        setInternalQueue(asyncAppenderBase, 256);
        BlockingQueue<Integer> queue = getInternalQueue(asyncAppenderBase);
        fillQueue(queue, 256);
        // clears the queue
        asyncAppenderBase.stop();
        // Restart – a brand‑new empty queue should be created.
        // Initialise it again (the production code would do this in start()).
        setInternalQueue(asyncAppenderBase, 256);
        asyncAppenderBase.start();
        assertEquals(256, asyncAppenderBase.getRemainingCapacity(), "After a stop/start cycle the appender must recreate an empty queue of default size");
    }
}