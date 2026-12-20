package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class AsyncAppenderBase_isQueueBelowDiscardingThreshold_Test {

    private static ContextBase context;

    private AsyncAppenderBase<Integer> asyncAppender;

    // -------------------------------------------------------------------------
    private static class DummyAppender extends AppenderBase<Integer> {

        @Override
        protected void append(Integer eventObject) {
            // no‑op
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        // attach a status listener so that any internal errors are visible during the test run
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.setContext(context);
        context.getStatusManager().add(listener);
        listener.start();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // attach a dummy appender so that start() will initialise the queue
        DummyAppender dummy = new DummyAppender();
        dummy.setContext(context);
        asyncAppender.addAppender(dummy);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the worker thread is stopped after each test
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    /**
     * Supplies the test data extracted from the JSON block.
     */
    private static Stream<Arguments> provideQueueThresholdScenarios() {
        return Stream.of(// UNDEFINED threshold (-1) – always false
        Arguments.of(10, -1, 0, false, "When discardingThreshold is UNDEFINED (-1) the method should never report the queue as below threshold, regardless of remaining capacity."), // Threshold 0 – never true because remainingCapacity >= 0
        Arguments.of(10, 0, 0, false, "Threshold set to 0 means the condition remainingCapacity < 0 can never be true; the method must return false."), // remainingCapacity == threshold (8) – false (strict <)
        Arguments.of(10, 8, 2, false, "Queue has 2 elements, remaining capacity is 8. Since remainingCapacity (8) is not less than discardingThreshold (8), the method returns false."), // remainingCapacity < threshold (7 < 8) – true
        Arguments.of(10, 8, 3, true, "Queue has 3 elements, remaining capacity is 7. 7 < 8, therefore the method returns true."), // remainingCapacity equals threshold (5) – false
        Arguments.of(10, 5, 5, false, "Queue is half‑full, remaining capacity equals the threshold (5). The comparison is strict (<), so the method returns false."), // queue full, threshold 1 – true
        Arguments.of(5, 1, 5, true, "Queue is full, remaining capacity is 0. 0 < 1, so the method reports the queue is below the discarding threshold."), // negative threshold other than UNDEFINED – always false
        Arguments.of(10, -5, 0, false, "A negative threshold (other than UNDEFINED) can never be satisfied because remainingCapacity is never negative; method returns false."), // threshold larger than capacity – true even when empty
        Arguments.of(10, 20, 0, true, "Threshold larger than the total capacity makes any non‑full queue (including an empty one) be considered below the threshold; method returns true."), // threshold larger than capacity – true with partial fill
        Arguments.of(10, 20, 6, true, "Even when the queue is partially filled, remaining capacity (4) is still less than a threshold of 20, so the method returns true."));
    }

    /**
     * When the discarding threshold is left at its default value
     * {@code UNDEFINED} the method must always return {@code false}
     * because {@code remainingCapacity} can never be less than -1.
     */
    @Test
    void whenThresholdUndefined_thenMethodReturnsFalse() {
        // default queue size is 256, we keep it unchanged
        asyncAppender.start();
        assertFalse(asyncAppender.isQueueBelowDiscardingThreshold(), "With UNDEFINED threshold the method should return false");
    }

    /**
     * Verify that the method returns {@code false} when the remaining capacity
     * is greater than or equal to the configured discarding threshold.
     */
    @Test
    void whenRemainingCapacityAboveThreshold_thenMethodReturnsFalse() {
        // small queue for deterministic test
        asyncAppender.setQueueSize(5);
        asyncAppender.setDiscardingThreshold(2);
        asyncAppender.start();
        // at this point the queue is empty, remainingCapacity = 5
        assertFalse(asyncAppender.isQueueBelowDiscardingThreshold(), "Empty queue should not be below the discarding threshold");
        // enqueue two elements → remainingCapacity = 3 (still > 2)
        asyncAppender.doAppend(1);
        asyncAppender.doAppend(2);
        assertFalse(asyncAppender.isQueueBelowDiscardingThreshold(), "Queue with remaining capacity 3 should not be below threshold 2");
    }

    /**
     * Verify that the method returns {@code true} when the remaining capacity
     * falls below the configured discarding threshold.
     */
    @Test
    void whenRemainingCapacityBelowThreshold_thenMethodReturnsTrue() {
        asyncAppender.setQueueSize(5);
        asyncAppender.setDiscardingThreshold(2);
        asyncAppender.start();
        // Fill the queue with 4 elements → remainingCapacity = 1 (< 2)
        asyncAppender.doAppend(10);
        asyncAppender.doAppend(20);
        asyncAppender.doAppend(30);
        asyncAppender.doAppend(40);
        assertTrue(asyncAppender.isQueueBelowDiscardingThreshold(), "Queue with remaining capacity 1 should be below threshold 2");
    }

    /**
     * Parameterised test that iterates over the scenarios described in the
     * supplied JSON. Each row defines:
     * <ul>
     *   <li>queueSize – total capacity of the internal queue</li>
     *   <li>discardingThreshold – the threshold to compare against</li>
     *   <li>initialQueueFill – how many elements are enqueued before the check</li>
     *   <li>expected – the boolean result we expect from the method</li>
     *   <li>description – a human readable explanation (used as the assertion message)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideQueueThresholdScenarios")
    void parameterised_isQueueBelowDiscardingThreshold(int queueSize, int discardingThreshold, int initialQueueFill, boolean expected, String description) {
        asyncAppender.setQueueSize(queueSize);
        asyncAppender.setDiscardingThreshold(discardingThreshold);
        asyncAppender.start();
        // Fill the queue with the requested number of elements.
        for (int i = 0; i < initialQueueFill; i++) {
            asyncAppender.doAppend(i);
        }
        assertEquals(expected, asyncAppender.isQueueBelowDiscardingThreshold(), description);
    }

    /**
     * If the appender has never been started the internal {@code blockingQueue}
     * is {@code null}. The method should therefore throw a {@link NullPointerException}.
     */
    @Test
    void whenNotStarted_thenIsQueueBelowDiscardingThresholdThrowsNPE() {
        // No start() call – queue is null.
        assertThrows(NullPointerException.class, () -> asyncAppender.isQueueBelowDiscardingThreshold(), "Calling isQueueBelowDiscardingThreshold() before start() should throw NPE");
    }

    /**
     * After a successful {@code start()} the queue is created, but {@code stop()}
     * clears it (sets {@code blockingQueue} to {@code null}). Subsequent calls
     * must throw {@link NullPointerException}.
     */
    @Test
    void whenStopped_thenIsQueueBelowDiscardingThresholdThrowsNPE() {
        asyncAppender.start();
        // clears the internal queue
        asyncAppender.stop();
        assertThrows(NullPointerException.class, () -> asyncAppender.isQueueBelowDiscardingThreshold(), "Calling isQueueBelowDiscardingThreshold() after stop() should throw NPE");
    }
}
