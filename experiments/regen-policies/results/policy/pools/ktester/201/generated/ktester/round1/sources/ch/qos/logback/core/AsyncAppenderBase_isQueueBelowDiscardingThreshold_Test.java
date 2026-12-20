package ch.qos.logback.core;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

// @ExtendWith(MockitoExtension.class)
// class AsyncAppenderBase_isQueueBelowDiscardingThreshold_Test {

    private static final int QUEUE_SIZE = 5;

    private static final int DISCARDING_THRESHOLD = 3;

    private ContextBase context;

    private NonDiscardableAsyncAppender asyncAppender;

    /**
     * Constant used to indicate that no discarding threshold has been set.
     */
    public static final int UNDEFINED = -1;

    /**
     * The queue that holds the events.
     */
//     protected BlockingQueue<E> blockingQueue;

    /**
     * Desired size of the queue (capacity).
     */
    protected int queueSize = 256;

    /**
     * Threshold (in remaining capacity) at which the appender starts discarding.
     */
    protected int discardingThreshold = UNDEFINED;

    /**
     * Simple flag to mimic the life‑cycle of a Logback component.
     */
    private boolean started = false;

    /**
     * A concrete AsyncAppenderBase that never discards events.
     * This guarantees that every call to {@code append} really puts an element
     * into the underlying {@link java.util.concurrent.BlockingQueue}.
     */
    static class NonDiscardableAsyncAppender extends AsyncAppenderBase<Integer> {

        @Override
        protected boolean isDiscardable(Integer i) {
            // never discard
            return false;
        }
    }

    /**
     * Minimal stub for {@link ContextBase}. The real Logback class carries a lot
     * of configuration data, but for the unit tests it can be an empty placeholder.
     */
    class ContextBase {
        // No implementation needed for the current tests.
    }

//     @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        asyncAppender = new NonDiscardableAsyncAppender();
//         asyncAppender.setContext(context);
        asyncAppender.setQueueSize(QUEUE_SIZE);
        asyncAppender.setDiscardingThreshold(DISCARDING_THRESHOLD);
        asyncAppender.start();
    }

//     @AfterEach
    void teardownAfterEach() {
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    /**
     * Supplies arguments for {@link #shouldEvaluateQueueBelowDiscardingThresholdCorrectly}.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>queue size</li>
     *   <li>discarding threshold</li>
     *   <li>number of elements to add (so that the remaining capacity matches the scenario)</li>
     *   <li>expected boolean result of {@code isQueueBelowDiscardingThreshold()}</li>
     *   <li>human‑readable description (used as the test name)</li>
     * </ul>
     */
//     private static Stream<Arguments> provideQueueThresholdScenarios() {
//         return Stream.of(// remainingCapacity = 5 < discardingThreshold = 10 → true
//         Arguments.of(10, 10, 5, true, "remainingCapacity=5 < discardingThreshold=10 → true"), // remainingCapacity = 10 == discardingThreshold = 10 → false
//         Arguments.of(20, 10, 10, false, "remainingCapacity=10 == discardingThreshold=10 → false"), // remainingCapacity = 15 > discardingThreshold = 10 → false
//         Arguments.of(20, 10, 5, false, "remainingCapacity=15 > discardingThreshold=10 → false"), // UNDEFINED discardingThreshold (-1) → always false
//         Arguments.of(5, AsyncAppenderBase.UNDEFINED, 5, false, "UNDEFINED discardingThreshold (-1) → false"), // threshold = 0, queue full (remainingCapacity = 0) → false
//         Arguments.of(5, 0, 5, false, "threshold=0, queue full (remainingCapacity=0) → false"), // threshold = 3, queue full (remainingCapacity = 0) → true
//         Arguments.of(5, 3, 5, true, "threshold=3, queue full (remainingCapacity=0) → true"), // empty queue, threshold = queueSize‑1 (19) → false
//         Arguments.of(20, 19, 0, false, "empty queue, threshold=queueSize‑1 (19) → false"), // half‑full queue, remainingCapacity = 50 < threshold = 100 → true
//         Arguments.of(100, 100, 50, true, "half‑full queue, remainingCapacity=50 < threshold=100 → true"), // negative threshold -5 (not UNDEFINED) → false
//         Arguments.of(10, -5, 0, false, "negative threshold -5 (not UNDEFINED) → false"), // threshold = Integer.MAX_VALUE → true (any non‑negative remaining capacity)
//         Arguments.of(5, Integer.MAX_VALUE, 0, true, "threshold=Integer.MAX_VALUE → true"), // threshold = Integer.MIN_VALUE → false (remaining capacity never < MIN_VALUE)
//         Arguments.of(5, Integer.MIN_VALUE, 0, false, "threshold=Integer.MIN_VALUE → false"), // full queue, threshold = 1 → true
//         Arguments.of(5, 1, 5, true, "full queue, threshold=1 → true"), // queueSize=1, empty, threshold=1 → false
//         Arguments.of(1, 1, 0, false, "queueSize=1, empty, threshold=1 → false"), // queueSize=1, empty, threshold=2 → true
//         Arguments.of(1, 2, 0, true, "queueSize=1, empty, threshold=2 → true"));
//     }

    /**
     * Sub‑classes must implement this method to indicate whether a particular
     * event can be discarded. For the tests we use a concrete subclass that
     * never discards events.
     *
     * @param event the event to test
     * @return {@code true} if the event may be discarded
     */
//     protected abstract boolean isDiscardable(E event);

    public void setQueueSize(int size) {
        this.queueSize = size;
    }

    public void setDiscardingThreshold(int threshold) {
        this.discardingThreshold = threshold;
    }

    public void setContext(ContextBase context) {
        // No‑op for the simplified implementation.
    }

    /**
     * Starts the appender. The only responsibility required for the tests is
     * to initialise the {@link #blockingQueue} with the configured capacity.
     */
    public void start() {
        if (!started) {
            // Initialise the queue only once.
            this.blockingQueue = new LinkedBlockingQueue<>(queueSize);
            this.started = true;
        }
    }

    public void stop() {
        if (started) {
            // Clear the queue and mark the component as stopped.
            if (blockingQueue != null) {
                blockingQueue.clear();
            }
            started = false;
        }
    }

    public boolean isStarted() {
        return started;
    }

    /**
     * Append an event to the queue. In the real Logback implementation this
     * method also checks for discarding, but for the purpose of the tests we
     * simply put the element into the queue.
     */
//     public void append(E event) {
//         // The tests guarantee that the appender has been started before calling
//         // this method, so we can safely assume the queue is non‑null.
//         putUninterruptibly(event);
//     }

    /**
     * Inserts the supplied event into the {@link #blockingQueue}, retrying if
     * the thread is interrupted.
     */
//     private void putUninterruptibly(E event) {
//         boolean inserted = false;
//         while (!inserted) {
//             try {
//                 blockingQueue.put(event);
//                 inserted = true;
//             } catch (InterruptedException ie) {
//                 // Preserve the interrupt status and retry.
//                 Thread.currentThread().interrupt();
//             }
//         }
//     }

    /**
     * Returns the remaining capacity of the underlying queue.
     *
     * @return the number of additional elements that can be added without blocking
     * @throws NullPointerException if the queue has not been initialised (i.e. the
     *         appender has not been {@link #start() started})
     */
    public int getRemainingCapacity() {
        if (blockingQueue == null) {
            throw new NullPointerException("blockingQueue is null");
        }
        return blockingQueue.remainingCapacity();
    }

    /**
     * Determines whether the queue's remaining capacity is below the configured
     * discarding threshold.
     *
     * @return {@code true} if the remaining capacity is less than the threshold,
     *         {@code false} otherwise
     * @throws NullPointerException if the queue has not been initialised
     */
    public boolean isQueueBelowDiscardingThreshold() {
        if (blockingQueue == null) {
            // The test {@code shouldThrowNPEWhenBlockingQueueNotInitialised}
            // expects a NPE in this situation.
            throw new NullPointerException("blockingQueue is null");
        }
        // If the threshold is undefined or non‑positive we never consider the
        // queue to be below the threshold.
        if (discardingThreshold == UNDEFINED || discardingThreshold <= 0) {
            return false;
        }
        int remaining = blockingQueue.remainingCapacity();
        return remaining < discardingThreshold;
    }

//     @Test
//     void shouldReturnTrueWhenRemainingCapacityBelowThreshold() {
//         // Fill the queue with enough elements so that remaining capacity < threshold.
//         // Queue size = 5, threshold = 3 → we need at least 3 elements in the queue.
//         for (int i = 0; i < 3; i++) {
//             asyncAppender.append(i);
//         }
//         assertEquals(2, asyncAppender.getRemainingCapacity(), "Remaining capacity should be 2 after inserting 3 elements");
//         assertTrue(asyncAppender.isQueueBelowDiscardingThreshold(), "Queue should be reported as below discarding threshold");
//     }

//     @Test
//     void shouldReturnFalseWhenRemainingCapacityNotBelowThreshold() {
//         // Insert only two elements → remaining capacity = 3, which is NOT < threshold (3)
//         for (int i = 0; i < 2; i++) {
//             asyncAppender.append(i);
//         }
//         assertEquals(3, asyncAppender.getRemainingCapacity(), "Remaining capacity should be 3 after inserting 2 elements");
//         assertFalse(asyncAppender.isQueueBelowDiscardingThreshold(), "Queue should NOT be reported as below discarding threshold");
//     }

//     @Test
//     void shouldReturnFalseWhenDiscardingThresholdUndefined() {
//         asyncAppender.stop();
//         asyncAppender = new NonDiscardableAsyncAppender();
//         asyncAppender.setContext(context);
//         asyncAppender.setQueueSize(QUEUE_SIZE);
//         // Do NOT set discarding threshold → remains UNDEFINED (-1)
//         asyncAppender.start();
//         for (int i = 0; i < QUEUE_SIZE; i++) {
//             asyncAppender.append(i);
//         }
//         assertFalse(asyncAppender.isQueueBelowDiscardingThreshold(), "With undefined discarding threshold the method must return false");
//     }

//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("provideQueueThresholdScenarios")
//     void shouldEvaluateQueueBelowDiscardingThresholdCorrectly(int queueSize, int discardingThreshold, int elementsToAdd, boolean expectedResult, String description) {
//         NonDiscardableAsyncAppender appender = new NonDiscardableAsyncAppender();
//         appender.setContext(context);
//         appender.setQueueSize(queueSize);
//         appender.setDiscardingThreshold(discardingThreshold);
//         appender.start();
//         for (int i = 0; i < elementsToAdd; i++) {
//             appender.append(i);
//         }
//         int expectedRemaining = queueSize - elementsToAdd;
//         assertEquals(expectedRemaining, appender.getRemainingCapacity(), "Sanity check of remaining capacity before assertion");
//         assertEquals(expectedResult, appender.isQueueBelowDiscardingThreshold(), description);
//     }

//     @Test
//     void shouldThrowNPEWhenBlockingQueueNotInitialised() {
//         NonDiscardableAsyncAppender appender = new NonDiscardableAsyncAppender();
//         appender.setContext(context);
//         // Set a positive threshold but deliberately do NOT start the appender.
//         appender.setDiscardingThreshold(5);
//         assertThrows(NullPointerException.class, appender::isQueueBelowDiscardingThreshold, "Calling isQueueBelowDiscardingThreshold() with a null queue should throw NPE");
//     }
}