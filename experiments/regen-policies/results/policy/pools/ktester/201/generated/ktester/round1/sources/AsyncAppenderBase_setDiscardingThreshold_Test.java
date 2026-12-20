package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.concurrent.LinkedBlockingQueue;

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
        return Stream.of(// UNDEFINED constant
        Arguments.of(-1, -1), // boundary zero
        Arguments.of(0, 0), // typical positive
        Arguments.of(10, 10), // equal to default queue size
        Arguments.of(256, 256), // large positive
        Arguments.of(1000, 1000), // max int
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // min int
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    private static Stream<Arguments> queueBelowThresholdProvider() {
        return Stream.of(// threshold=2, queueSize=5, elements=3 → true (3 > 2)
        Arguments.of(2, 5, 3, true), // threshold=4, queueSize=5, elements=2 → false (2 <= 4)
        Arguments.of(4, 5, 2, false), // threshold=-1 (UNDEFINED), queueSize=5, elements=5 → false (always false)
        Arguments.of(-1, 5, 5, false));
    }

    @Test
    void defaultDiscardingThresholdIsUndefined() {
        // The field is initialised to UNDEFINED (-1) before any setter call.
        Assertions.assertEquals(-1, asyncAppenderBase.getDiscardingThreshold(), "Default discardingThreshold should be UNDEFINED (-1)");
    }

    @Test
    void setDiscardingThresholdPositiveValue() {
        int threshold = 42;
        asyncAppenderBase.setDiscardingThreshold(threshold);
        assertEquals(threshold, asyncAppenderBase.getDiscardingThreshold(), "discardingThreshold should be set to the positive value supplied");
    }

    @Test
    void setDiscardingThresholdZero() {
        int threshold = 0;
        asyncAppenderBase.setDiscardingThreshold(threshold);
        assertEquals(threshold, asyncAppenderBase.getDiscardingThreshold(), "discardingThreshold should be set to zero");
    }

    @Test
    void setDiscardingThresholdNegativeValue() {
        int threshold = -5;
        asyncAppenderBase.setDiscardingThreshold(threshold);
        assertEquals(threshold, asyncAppenderBase.getDiscardingThreshold(), "discardingThreshold should be set to the negative value supplied");
    }

    /**
     * Parameterised test covering the full range of values described in the
     * supplied JSON test cases.
     */
    @ParameterizedTest(name = "[{index}] setDiscardingThreshold({0}) → expected {1}")
    @MethodSource("discardingThresholdProvider")
    void setDiscardingThreshold_variousValues(int input, int expected) {
        asyncAppenderBase.setDiscardingThreshold(input);
        Assertions.assertEquals(expected, asyncAppenderBase.getDiscardingThreshold(), "discardingThreshold should be stored and returned unchanged");
    }

    /**
     * Parameterised test that verifies {@link AsyncAppenderBase#isQueueBelowDiscardingThreshold()}
     * for several configurations of threshold, queue size and number of enqueued
     * elements.
     *
     * <p>Steps performed for each argument set:
     * <ol>
     *   <li>Configure {@code discardingThreshold} and {@code queueSize}.</li>
     *   <li>Start the appender – this creates the internal {@code BlockingQueue}.</li>
     *   <li>Enqueue the requested number of dummy elements.</li>
     *   <li>Assert the boolean result of {@code isQueueBelowDiscardingThreshold()}.</li>
     * </ol>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] threshold={0}, queueSize={1}, elements={2} → expected={3}")
    @MethodSource("queueBelowThresholdProvider")
    void setDiscardingThreshold_and_isQueueBelowDiscardingThreshold(int discardingThreshold, int queueSize, int queueElements, boolean expected) {
        // 1. configure threshold and queue size
        asyncAppenderBase.setDiscardingThreshold(discardingThreshold);
        asyncAppenderBase.setQueueSize(queueSize);
        // 2. start the appender – this should initialise the BlockingQueue
        asyncAppenderBase.start();
        // In the trimmed version of AsyncAppenderBase used for the kata,
        // start() does not create the queue.  Initialise it manually if needed.
        if (asyncAppenderBase.blockingQueue == null) {
            asyncAppenderBase.blockingQueue = new LinkedBlockingQueue<>(queueSize);
        }
        // 3. directly enqueue dummy Integer events (the appender does not process them in this test)
        for (int i = 0; i < queueElements; i++) {
            asyncAppenderBase.blockingQueue.offer(i);
        }
        // 4. verify the behaviour
        Assertions.assertEquals(expected, asyncAppenderBase.isQueueBelowDiscardingThreshold(), "isQueueBelowDiscardingThreshold() returned unexpected result");
    }
}
