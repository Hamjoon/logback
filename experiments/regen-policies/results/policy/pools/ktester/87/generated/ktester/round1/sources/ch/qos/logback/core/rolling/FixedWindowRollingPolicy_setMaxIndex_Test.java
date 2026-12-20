package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FixedWindowRollingPolicy_setMaxIndex_Test {

    private FixedWindowRollingPolicy policy;

    /**
     * A minimal valid pattern required by FixedWindowRollingPolicy
     */
    private static final String DUMMY_PATTERN = "log-%i.txt";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference; helps GC in larger test suites.
        policy = null;
    }

    private static Stream<Arguments> provideTypicalValues() {
        return Stream.of(Arguments.of(5), Arguments.of(0), Arguments.of(-3), Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    private static Stream<Arguments> provideMinMaxCombinations() {
        return Stream.of(// (max‑min+1) = 5
        Arguments.of(3, 7, 5), // Edge case where max < min → negative window size
        Arguments.of(10, 5, -4));
    }

    private static Stream<Arguments> provideNearBoundaryValues() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE - 1), Arguments.of(Integer.MIN_VALUE + 1));
    }

    @Test
    @DisplayName("Default maxIndex should be 7 as defined by the constructor")
    void defaultMaxIndex_isCorrect() {
        int actual = policy.getMaxIndex();
        assertEquals(7, actual, "The default maxIndex should be 7 according to the class constructor.");
    }

    @Test
    @DisplayName("setMaxIndex should update the maxIndex field")
    void setMaxIndex_updatesValue() {
        int newMaxIndex = 15;
        policy.setMaxIndex(newMaxIndex);
        assertEquals(newMaxIndex, policy.getMaxIndex(), "setMaxIndex should store the provided value and be returned by getMaxIndex.");
    }

    @Test
    @DisplayName("setMaxIndex should accept zero and negative values without throwing")
    void setMaxIndex_allowsZeroAndNegative() {
        policy.setMaxIndex(0);
        assertEquals(0, policy.getMaxIndex(), "setMaxIndex should allow zero as a valid value.");
        int negativeValue = -3;
        policy.setMaxIndex(negativeValue);
        assertEquals(negativeValue, policy.getMaxIndex(), "setMaxIndex should allow negative values (policy does not validate range).");
    }

    @ParameterizedTest(name = "[{index}] setMaxIndex({0}) → getMaxIndex() = {0}")
    @MethodSource("provideTypicalValues")
    @DisplayName("setMaxIndex functionality – typical, zero, negative and int limits")
    void setMaxIndex_typicalValues(int input) {
        policy.setMaxIndex(input);
        assertEquals(input, policy.getMaxIndex(), () -> "After setting maxIndex to " + input + " the getter should return the same value.");
    }

    @Test
    @DisplayName("setMaxIndex idempotence – later call overrides earlier one")
    void setMaxIndex_idempotence() {
        policy.setMaxIndex(10);
        assertEquals(10, policy.getMaxIndex(), "First assignment should be stored correctly.");
        policy.setMaxIndex(20);
        assertEquals(20, policy.getMaxIndex(), "Second assignment must overwrite the first value.");
    }

    @Test
    @DisplayName("setMaxIndex after start() should still assign the field")
    void setMaxIndex_afterStart() {
        // The policy needs a file name pattern before it can be started.
        policy.setFileNamePattern(DUMMY_PATTERN);
        // start the policy – may initialise internal state
        policy.start();
        policy.setMaxIndex(8);
        assertEquals(8, policy.getMaxIndex(), "setMaxIndex must work even after the policy has been started.");
    }

    @ParameterizedTest(name = "[{index}] min={0}, max={1} → windowSize={2}")
    @MethodSource("provideMinMaxCombinations")
    @DisplayName("setMaxIndex together with setMinIndex influences getMaxWindowSize()")
    void setMaxIndex_andMinIndex_windowSize(int min, int max, int expectedWindowSize) {
        policy.setMinIndex(min);
        policy.setMaxIndex(max);
        // The window size is calculated during start(), so we need to start the policy.
        policy.setFileNamePattern(DUMMY_PATTERN);
        policy.start();
        assertEquals(expectedWindowSize, policy.getMaxWindowSize(), () -> String.format("With minIndex=%d and maxIndex=%d, expected window size %d", min, max, expectedWindowSize));
    }

    @ParameterizedTest(name = "[{index}] setMaxIndex({0}) → getMaxIndex() = {0}")
    @MethodSource("provideNearBoundaryValues")
    @DisplayName("setMaxIndex near Integer limits (but not the extreme values)")
    void setMaxIndex_nearBoundary(int input) {
        policy.setMaxIndex(input);
        assertEquals(input, policy.getMaxIndex(), () -> "Setter should correctly store near‑boundary value " + input);
    }
}
