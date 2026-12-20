package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FixedDelay_nextDelay_Test {

    static Stream<Arguments> initialDelayReturnedOnFirstCall() {
        return Stream.of(// first call only
        Arguments.of(1000L, 5000L, new long[] { 1000L }));
    }

    static Stream<Arguments> subsequentCallsReturnSubsequentDelay() {
        return Stream.of(// first, second, third
        Arguments.of(300L, 2000L, new long[] { 300L, 2000L, 2000L }));
    }

    static Stream<Arguments> zeroAndNegativeDelayValues() {
        return Stream.of(// both zero
        Arguments.of(0L, 0L, new long[] { 0L, 0L }), // negative initial and subsequent
        Arguments.of(-50L, -100L, new long[] { -50L, -100L, -100L }));
    }

    static Stream<Arguments> largeDelayValuesOverflowCheck() {
        return Stream.of(Arguments.of(123456789L, Long.MAX_VALUE, new long[] { 123456789L, Long.MAX_VALUE }));
    }

    static Stream<Arguments> initialZeroPositiveSubsequent() {
        return Stream.of(Arguments.of(0L, 5000L, new long[] { 0L, 5000L }));
    }

    static Stream<Arguments> positiveInitialZeroSubsequent() {
        return Stream.of(Arguments.of(1234L, 0L, new long[] { 1234L, 0L }));
    }

    static Stream<Arguments> negativeSubsequentZeroInitial() {
        return Stream.of(Arguments.of(0L, -2000L, new long[] { 0L, -2000L }));
    }

    static Stream<Arguments> mixedSignDelays() {
        return Stream.of(Arguments.of(-250L, 750L, new long[] { -250L, 750L }));
    }

    static Stream<Arguments> maxInitialZeroSubsequent() {
        return Stream.of(Arguments.of(Long.MAX_VALUE, 0L, new long[] { Long.MAX_VALUE, 0L }));
    }

    static Stream<Arguments> minSubsequentZeroInitial() {
        return Stream.of(Arguments.of(0L, Long.MIN_VALUE, new long[] { 0L, Long.MIN_VALUE }));
    }

    static Stream<Arguments> identicalDelays() {
        return Stream.of(Arguments.of(7777L, 7777L, new long[] { 7777L, 7777L, 7777L }));
    }

    static Stream<Arguments> repeatedCallsConsistency() {
        return Stream.of(Arguments.of(17L, 42L, new long[] { 17L, 42L, 42L, 42L, 42L }));
    }

    @Test
    void nextDelay_returnsInitialDelayThenSubsequentDelay() {
        // given
        long initialDelay = 100L;
        long subsequentDelay = 200L;
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        // when
        // should return initialDelay
        long first = fixedDelay.nextDelay();
        // should return subsequentDelay
        long second = fixedDelay.nextDelay();
        // should keep returning subsequentDelay
        long third = fixedDelay.nextDelay();
        // then
        assertEquals(initialDelay, first, "First call should return the initial delay");
        assertEquals(subsequentDelay, second, "Second call should return the subsequent delay");
        assertEquals(subsequentDelay, third, "Subsequent calls should keep returning the subsequent delay");
    }

    @Test
    void nextDelay_withSingleDelayConstructor_alwaysReturnsSameDelay() {
        // given
        long delay = 42L;
        // uses the int constructor
        FixedDelay fixedDelay = new FixedDelay((int) delay);
        // when / then
        for (int i = 0; i < 5; i++) {
            long value = fixedDelay.nextDelay();
            assertEquals(delay, value, "All calls should return the same delay when constructed with a single value");
        }
    }

    @Test
    void nextDelay_handlesZeroAndNegativeDelays() {
        // given zero delay
        FixedDelay zeroDelay = new FixedDelay(0L, 0L);
        // and negative delay
        FixedDelay negativeDelay = new FixedDelay(-10L, -20L);
        // when & then for zero delay
        assertEquals(0L, zeroDelay.nextDelay(), "Zero initial delay should be returned");
        assertEquals(0L, zeroDelay.nextDelay(), "Subsequent zero delay should be returned");
        // when & then for negative delay
        assertEquals(-10L, negativeDelay.nextDelay(), "Negative initial delay should be returned");
        assertEquals(-20L, negativeDelay.nextDelay(), "Negative subsequent delay should be returned");
        assertEquals(-20L, negativeDelay.nextDelay(), "Further calls should keep returning the negative subsequent delay");
    }

    @ParameterizedTest(name = "[{index}] initial={0}, subsequent={1}")
    @MethodSource("initialDelayReturnedOnFirstCall")
    void initialDelayReturnedOnFirstCall(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] subsequent={1}, initial={0}")
    @MethodSource("subsequentCallsReturnSubsequentDelay")
    void subsequentCallsReturnSubsequentDelay(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] zero/negative delays (initial={0}, subsequent={1})")
    @MethodSource("zeroAndNegativeDelayValues")
    void zeroAndNegativeDelayValues(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] large values (initial={0}, subsequent={1})")
    @MethodSource("largeDelayValuesOverflowCheck")
    void largeDelayValuesOverflowCheck(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] initial zero, positive subsequent (initial={0}, subsequent={1})")
    @MethodSource("initialZeroPositiveSubsequent")
    void initialZeroPositiveSubsequent(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] positive initial, zero subsequent (initial={0}, subsequent={1})")
    @MethodSource("positiveInitialZeroSubsequent")
    void positiveInitialZeroSubsequent(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] negative subsequent, zero initial (initial={0}, subsequent={1})")
    @MethodSource("negativeSubsequentZeroInitial")
    void negativeSubsequentZeroInitial(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] mixed sign delays (initial={0}, subsequent={1})")
    @MethodSource("mixedSignDelays")
    void mixedSignDelays(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] max initial, zero subsequent (initial={0}, subsequent={1})")
    @MethodSource("maxInitialZeroSubsequent")
    void maxInitialZeroSubsequent(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] min subsequent, zero initial (initial={0}, subsequent={1})")
    @MethodSource("minSubsequentZeroInitial")
    void minSubsequentZeroInitial(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] identical delays (initial={0}, subsequent={1})")
    @MethodSource("identicalDelays")
    void identicalDelays(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (identical=%d)", i + 1, expected[i], initialDelay));
        }
    }

    @ParameterizedTest(name = "[{index}] repeated calls consistency (initial={0}, subsequent={1})")
    @MethodSource("repeatedCallsConsistency")
    void repeatedCallsConsistency(long initialDelay, long subsequentDelay, long[] expected) {
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);
        for (int i = 0; i < expected.length; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(expected[i], actual, String.format("Call %d should return %d (initial=%d, subsequent=%d)", i + 1, expected[i], initialDelay, subsequentDelay));
        }
    }
}