package ch.qos.logback.core;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_isQueueBelowDiscardingThreshold_Test {

    private static final int QUEUE_SIZE = 5;

    private static final int DISCARDING_THRESHOLD = 3;

    private ContextBase context;

    private NonDiscardableAsyncAppender asyncAppender;

    private static final int DEFAULT_QUEUE_SIZE = 5;

    private static final int DEFAULT_DISCARDING_THRESHOLD = 3;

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

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        asyncAppender = new NonDiscardableAsyncAppender();
        asyncAppender.setContext(context);
        asyncAppender.setQueueSize(DEFAULT_QUEUE_SIZE);
        asyncAppender.setDiscardingThreshold(DEFAULT_DISCARDING_THRESHOLD);
        // creates the BlockingQueue with the configured size
        asyncAppender.start();
    }

    @AfterEach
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
    private static Stream<Arguments> provideQueueThresholdScenarios() {
        return Stream.of(// 1. remaining capacity (5) < discardingThreshold (10) → true
        Arguments.of(10, 10, 5, true, "remainingCapacity=5 < discardingThreshold=10 → true"), // 2. remaining capacity (10) == discardingThreshold (10) → false
        Arguments.of(20, 10, 10, false, "remainingCapacity=10 == discardingThreshold=10 → false"), // 3. remaining capacity (15) > discardingThreshold (10) → false
        Arguments.of(20, 10, 5, false, "remainingCapacity=15 > discardingThreshold=10 → false"), // 4. discardingThreshold = UNDEFINED (-1) → always false
        Arguments.of(5, AsyncAppenderBase.UNDEFINED, 5, false, "UNDEFINED discardingThreshold (-1) → false"), // 5. discardingThreshold = 0, queue full (remainingCapacity=0) → false
        Arguments.of(5, 0, 5, false, "threshold=0, queue full (remainingCapacity=0) → false"), // 6. discardingThreshold = 3, queue full (remainingCapacity=0) → true
        Arguments.of(5, 3, 5, true, "threshold=3, queue full (remainingCapacity=0) → true"), // 7. empty queue, threshold = queueSize‑1 → false
        Arguments.of(20, 19, 0, false, "empty queue, threshold=queueSize‑1 (19) → false"), // 8. half‑full queue, threshold larger than any possible remaining capacity → true
        Arguments.of(100, 100, 50, true, "half‑full queue, remainingCapacity=50 < threshold=100 → true"), // 9. negative threshold other than UNDEFINED (e.g., -5) → false
        Arguments.of(10, -5, 0, false, "negative threshold -5 (not UNDEFINED) → false"), // 10. threshold = Integer.MAX_VALUE → true (any non‑negative remaining capacity)
        Arguments.of(5, Integer.MAX_VALUE, 0, true, "threshold=Integer.MAX_VALUE → true"), // 11. threshold = Integer.MIN_VALUE → false (remaining capacity never < MIN_VALUE)
        Arguments.of(5, Integer.MIN_VALUE, 0, false, "threshold=Integer.MIN_VALUE → false"), // 12. queue full, threshold = 1 → true
        Arguments.of(5, 1, 5, true, "full queue, threshold=1 → true"), // 13. queue size 1, empty, threshold = 1 → false
        Arguments.of(1, 1, 0, false, "queueSize=1, empty, threshold=1 → false"), // 14. queue size 1, empty, threshold = 2 → true
        Arguments.of(1, 2, 0, true, "queueSize=1, empty, threshold=2 → true"));
    }

    /**
     * When the remaining capacity of the queue is less than the configured
     * discarding threshold the method must return {@code true}.
     */
    @Test
    void shouldReturnTrueWhenRemainingCapacityBelowThreshold() {
        // Fill the queue with enough elements so that remaining capacity < threshold.
        // Queue size = 5, threshold = 3 → we need at least 3 elements in the queue.
        for (int i = 0; i < 3; i++) {
            // each append puts an element into the queue
            asyncAppender.append(i);
        }
        // Verify the internal state via the public accessor for sanity.
        assertEquals(2, asyncAppender.getRemainingCapacity(), "Remaining capacity should be 2 after inserting 3 elements");
        // The method under test.
        assertTrue(asyncAppender.isQueueBelowDiscardingThreshold(), "Queue should be reported as below discarding threshold");
    }

    /**
     * When the remaining capacity of the queue is **not** less than the
     * discarding threshold the method must return {@code false}.
     */
    @Test
    void shouldReturnFalseWhenRemainingCapacityNotBelowThreshold() {
        // Insert only two elements → remaining capacity = 3, which is NOT < threshold (3)
        for (int i = 0; i < 2; i++) {
            asyncAppender.append(i);
        }
        assertEquals(3, asyncAppender.getRemainingCapacity(), "Remaining capacity should be 3 after inserting 2 elements");
        assertFalse(asyncAppender.isQueueBelowDiscardingThreshold(), "Queue should NOT be reported as below discarding threshold");
    }

    /**
     * If the discarding threshold is left undefined (value {@code -1}) the method
     * should always return {@code false} because the comparison can never be true.
     */
    @Test
    void shouldReturnFalseWhenDiscardingThresholdUndefined() {
        // stop the previous instance
        asyncAppender.stop();
        asyncAppender = new NonDiscardableAsyncAppender();
        asyncAppender.setContext(context);
        asyncAppender.setQueueSize(QUEUE_SIZE);
        // Do NOT set discarding threshold → remains UNDEFINED (-1)
        asyncAppender.start();
        // Fill the queue completely.
        for (int i = 0; i < QUEUE_SIZE; i++) {
            asyncAppender.append(i);
        }
        // Even though the queue is full, the method must return false.
        assertFalse(asyncAppender.isQueueBelowDiscardingThreshold(), "With undefined discarding threshold the method must return false");
    }

    /**
     * Parameterized test covering a wide range of remaining‑capacity / threshold
     * combinations, including edge values such as {@code UNDEFINED}, zero,
     * negative and extreme integer values.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideQueueThresholdScenarios")
    void shouldEvaluateQueueBelowDiscardingThresholdCorrectly(int queueSize, int discardingThreshold, int elementsToAdd, boolean expectedResult, String description) {
        // Build a fresh appender for each parameter set.
        NonDiscardableAsyncAppender appender = new NonDiscardableAsyncAppender();
        appender.setContext(context);
        appender.setQueueSize(queueSize);
        appender.setDiscardingThreshold(discardingThreshold);
        appender.start();
        // Fill the queue with the required number of elements.
        for (int i = 0; i < elementsToAdd; i++) {
            appender.append(i);
        }
        // Sanity check – the public accessor should match the expected remaining capacity.
        int expectedRemaining = queueSize - elementsToAdd;
        assertEquals(expectedRemaining, appender.getRemainingCapacity(), "Sanity check of remaining capacity before assertion");
        // The method under test.
        assertEquals(expectedResult, appender.isQueueBelowDiscardingThreshold(), description);
    }

    /**
     * Verifies that a {@link NullPointerException} is thrown when the internal
     * {@code blockingQueue} has not been initialised (i.e. {@code start()} has not
     * been called) but a positive discarding threshold is set.
     */
    @Test
    void shouldThrowNPEWhenBlockingQueueNotInitialised() {
        NonDiscardableAsyncAppender appender = new NonDiscardableAsyncAppender();
        appender.setContext(context);
        // Set a positive threshold but deliberately do NOT start the appender.
        appender.setDiscardingThreshold(5);
        // The queue is still {@code null}; invoking the method must throw NPE.
        assertThrows(NullPointerException.class, appender::isQueueBelowDiscardingThreshold, "Calling isQueueBelowDiscardingThreshold() with a null queue should throw NPE");
    }
}
