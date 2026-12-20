package ch.qos.logback.core;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link AsyncAppenderBase#setDiscardingThreshold(int)} and
 * {@link AsyncAppenderBase#isQueueBelowDiscardingThreshold()}.
 */
@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_setDiscardingThreshold_Test {

    private static Context context;
    private AsyncAppenderBase<Integer> asyncAppenderBase;

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context instance for all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
    }

    private static Stream<Arguments> discardingThresholdProvider() {
        return Stream.of(
                Arguments.of(-1, -1),                     // UNDEFINED
                Arguments.of(0, 0),                       // zero
                Arguments.of(10, 10),                     // typical positive
                Arguments.of(256, 256),                   // equal to default queue size
                Arguments.of(1000, 1000),                 // larger positive
                Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE),
                Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE)
        );
    }

    private static Stream<Arguments> queueBelowThresholdProvider() {
        return Stream.of(
                // threshold, queueSize, elements, expectedResult
                Arguments.of(2, 5, 3, true),   // 3 > 2  → true
                Arguments.of(-1, 5, 5, false), // UNDEFINED → false
                Arguments.of(4, 5, 2, false)  // 2 <= 4 → false
        );
    }

    @Test
    void defaultDiscardingThresholdIsUndefined() {
        Assertions.assertEquals(-1, asyncAppenderBase.getDiscardingThreshold(),
                "Default discardingThreshold should be UNDEFINED (-1)");
    }

    @Test
    void setDiscardingThresholdPositiveValue() {
        int threshold = 42;
        asyncAppenderBase.setDiscardingThreshold(threshold);
        assertEquals(threshold, asyncAppenderBase.getDiscardingThreshold(),
                "discardingThreshold should be set to the positive value supplied");
    }

    @Test
    void setDiscardingThresholdZero() {
        int threshold = 0;
        asyncAppenderBase.setDiscardingThreshold(threshold);
        assertEquals(threshold, asyncAppenderBase.getDiscardingThreshold(),
                "discardingThreshold should be set to zero");
    }

    @Test
    void setDiscardingThresholdNegativeValue() {
        int threshold = -5;
        asyncAppenderBase.setDiscardingThreshold(threshold);
        assertEquals(threshold, asyncAppenderBase.getDiscardingThreshold(),
                "discardingThreshold should be set to the negative value supplied");
    }

    @ParameterizedTest(name = "[{index}] setDiscardingThreshold({0}) → expected {1}")
    @MethodSource("discardingThresholdProvider")
    void setDiscardingThreshold_variousValues(int input, int expected) {
        asyncAppenderBase.setDiscardingThreshold(input);
        Assertions.assertEquals(expected, asyncAppenderBase.getDiscardingThreshold(),
                "discardingThreshold should be stored and returned unchanged");
    }

    @ParameterizedTest(name = "[{index}] threshold={0}, queueSize={1}, elements={2} → expected={3}")
    @MethodSource("queueBelowThresholdProvider")
    void setDiscardingThreshold_and_isQueueBelowDiscardingThreshold(int discardingThreshold,
                                                                    int queueSize,
                                                                    int queueElements,
                                                                    boolean expected) {
        // configure threshold and queue size
        asyncAppenderBase.setDiscardingThreshold(discardingThreshold);
        asyncAppenderBase.setQueueSize(queueSize);
        // start the appender – creates the internal BlockingQueue
        asyncAppenderBase.start();

        // obtain the queue (protected field, accessible because test is in same package)
        BlockingQueue<Integer> q = asyncAppenderBase.blockingQueue;
        if (q == null) {
            // fallback – should not happen, but guard against NPE
            asyncAppenderBase.blockingQueue = new LinkedBlockingQueue<>(queueSize);
            q = asyncAppenderBase.blockingQueue;
        }

        // enqueue dummy elements
        for (int i = 0; i < queueElements; i++) {
            q.offer(i);
        }

        // verify the behaviour
        Assertions.assertEquals(expected, asyncAppenderBase.isQueueBelowDiscardingThreshold(),
                "isQueueBelowDiscardingThreshold() returned unexpected result");
    }
}