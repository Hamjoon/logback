package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FixedDelay_nextDelay_Test {

    static Stream<Arguments> initialDelayProvider() {
        return Stream.of(arguments(0L, 100L, 0L), arguments(50L, 100L, 50L));
    }

    static Stream<Arguments> subsequentDelayProvider() {
        return Stream.of(arguments(0L, 100L, 100L), arguments(50L, 100L, 100L));
    }

    static Stream<Arguments> repeatedCallsProvider() {
        return Stream.of(arguments(30L, 30L), arguments(7L, 7L));
    }

    static Stream<Arguments> zeroSubsequentProvider() {
        return Stream.of(arguments(25L, 0L));
    }

    static Stream<Arguments> negativeDelayProvider() {
        return Stream.of(arguments(-10L, -20L, -20L));
    }

    static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(// both MAX_VALUE – every call returns MAX_VALUE
        arguments(Long.MAX_VALUE, Long.MAX_VALUE, new long[] { Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE }), // initial 0, subsequent MAX_VALUE – first 0 then MAX_VALUE thereafter
        arguments(0L, Long.MAX_VALUE, new long[] { 0L, Long.MAX_VALUE, Long.MAX_VALUE }), // both MIN_VALUE – every call returns MIN_VALUE
        arguments(Long.MIN_VALUE, Long.MIN_VALUE, new long[] { Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE }));
    }

    static Stream<Arguments> multipleSuccessiveCallsProvider() {
        return Stream.of(arguments(15L, 40L, 40L));
    }

    @Test
    void nextDelay_returnsInitialDelay_thenSubsequentDelay() {
        long initialDelay = 5L;
        long subsequentDelay = 10L;
        FixedDelay delayStrategy = new FixedDelay(initialDelay, subsequentDelay);
        long first = delayStrategy.nextDelay();
        assertEquals(initialDelay, first, "First call should return the initial delay");
        long second = delayStrategy.nextDelay();
        assertEquals(subsequentDelay, second, "Second call should return the subsequent delay");
        long third = delayStrategy.nextDelay();
        assertEquals(subsequentDelay, third, "Further calls should continue to return the subsequent delay");
    }

    @Test
    void singleIntConstructor_usesSameDelayForInitialAndSubsequent() {
        int delay = 7;
        FixedDelay delayStrategy = new FixedDelay(delay);
        long first = delayStrategy.nextDelay();
        assertEquals(delay, first, "First call should return the delay supplied to the single‑int constructor");
        long second = delayStrategy.nextDelay();
        assertEquals(delay, second, "Subsequent calls should return the same delay as the constructor argument");
    }

    @Test
    void nextDelay_withZeroDelays_behavesConsistently() {
        FixedDelay delayStrategy = new FixedDelay(0L, 0L);
        for (int i = 0; i < 3; i++) {
            assertEquals(0L, delayStrategy.nextDelay(), "Call #" + (i + 1) + " should return zero delay");
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] initial={0}, subsequent={1} → first={2}")
    @MethodSource("initialDelayProvider")
    void initialDelayBehavior_returnsInitialValue(long initialDelay, long subsequentDelay, long expectedFirst) {
        FixedDelay fd = new FixedDelay(initialDelay, subsequentDelay);
        long first = fd.nextDelay();
        assertEquals(expectedFirst, first, () -> String.format("First call should return %d (initial=%d, subsequent=%d)", expectedFirst, initialDelay, subsequentDelay));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] initial={0}, subsequent={1} → second={2}")
    @MethodSource("subsequentDelayProvider")
    void subsequentDelayBehavior_returnsSubsequentValue(long initialDelay, long subsequentDelay, long expectedSecond) {
        FixedDelay fd = new FixedDelay(initialDelay, subsequentDelay);
        // first call – ignore result
        fd.nextDelay();
        long second = fd.nextDelay();
        assertEquals(expectedSecond, second, () -> String.format("Second call should return %d (initial=%d, subsequent=%d)", expectedSecond, initialDelay, subsequentDelay));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] delay={0} → allCalls={1}")
    @MethodSource("repeatedCallsProvider")
    void repeatedCallsConsistency_whenInitialEqualsSubsequent_returnsSameValue(long delay, long expected) {
        FixedDelay fd = new FixedDelay(delay, delay);
        for (int i = 0; i < 4; i++) {
            final int callNumber = i + 1;
            final long expectedValue = expected;
            long value = fd.nextDelay();
            assertEquals(expectedValue, value, () -> String.format("Call #%d should return %d when both delays are %d", callNumber, expectedValue, delay));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] initial={0}, subsequent=0 → second={1}")
    @MethodSource("zeroSubsequentProvider")
    void zeroSubsequentDelay_returnsZeroAfterFirstCall(long initialDelay, long expectedSecond) {
        FixedDelay fd = new FixedDelay(initialDelay, 0L);
        // first call returns initialDelay (not asserted here)
        fd.nextDelay();
        long second = fd.nextDelay();
        assertEquals(expectedSecond, second, () -> String.format("Second call should be 0 when subsequentDelay=0 (initial=%d)", initialDelay));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] initial={0}, subsequent={1} → second={2}")
    @MethodSource("negativeDelayProvider")
    void negativeDelayValues_areHandledCorrectly(long initialDelay, long subsequentDelay, long expectedSecond) {
        FixedDelay fd = new FixedDelay(initialDelay, subsequentDelay);
        // first call (negative initial)
        fd.nextDelay();
        long second = fd.nextDelay();
        assertEquals(expectedSecond, second, () -> String.format("Second call should return %d for negative delays (initial=%d, subsequent=%d)", expectedSecond, initialDelay, subsequentDelay));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] initial={0}, subsequent={1} → calls={2}")
    @MethodSource("boundaryValuesProvider")
    void boundaryLongValues_behaveWithoutOverflow(long initialDelay, long subsequentDelay, long[] expectedSequence) {
        FixedDelay fd = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expectedSequence.length; i++) {
            final int callIdx = i + 1;
            final long expectedVal = expectedSequence[i];
            long actual = fd.nextDelay();
            assertEquals(expectedVal, actual, () -> String.format("Call #%d should return %d (initial=%d, subsequent=%d)", callIdx, expectedVal, initialDelay, subsequentDelay));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] initial={0}, subsequent={1} → repeated={2}")
    @MethodSource("multipleSuccessiveCallsProvider")
    void multipleSuccessiveCalls_returnSubsequentAfterFirst(long initialDelay, long subsequentDelay, long expectedAfterFirst) {
        FixedDelay fd = new FixedDelay(initialDelay, subsequentDelay);
        // first call – consumes the initial value
        fd.nextDelay();
        for (int i = 2; i <= 4; i++) {
            final int callIdx = i;
            final long expectedVal = expectedAfterFirst;
            long value = fd.nextDelay();
            assertEquals(expectedVal, value, () -> String.format("Call #%d should return %d (initial=%d, subsequent=%d)", callIdx, expectedVal, initialDelay, subsequentDelay));
        }
    }
}
