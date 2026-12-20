package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class FixedWindowRollingPolicy_setMaxIndex_Test {

    private FixedWindowRollingPolicy policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        policy = null;
    }

    private static Stream<Arguments> provideTypicalValues() {
        return Stream.of(// typical positive
        Arguments.of(5), // zero
        Arguments.of(0), // negative
        Arguments.of(-3), // max int
        Arguments.of(Integer.MAX_VALUE), // min int
        Arguments.of(Integer.MIN_VALUE));
    }

    private static Stream<Arguments> provideMinMaxCombinations() {
        return Stream.of(// (max‑min+1) = 5
        Arguments.of(3, 7, 5), // Edge case where max < min → negative window size
        Arguments.of(10, 5, -4));
    }

    private static Stream<Arguments> provideNearBoundaryValues() {
        return Stream.of(// 2147483646
        Arguments.of(Integer.MAX_VALUE - 1), // -2147483647
        Arguments.of(Integer.MIN_VALUE + 1));
    }

    @Test
    @DisplayName("Default maxIndex should be 7 as defined by the constructor")
    void defaultMaxIndex_isCorrect() {
        // Given – the policy has just been instantiated (handled in @BeforeEach)
        // When – we retrieve the max index
        int actual = policy.getMaxIndex();
        // Then – it should match the constructor's default value (7)
        assertEquals(7, actual, "The default maxIndex should be 7 according to the class constructor.");
    }

    @Test
    @DisplayName("setMaxIndex should update the maxIndex field")
    void setMaxIndex_updatesValue() {
        // Given – a new value to set
        int newMaxIndex = 15;
        // When – we invoke the setter
        policy.setMaxIndex(newMaxIndex);
        // Then – the getter should return the newly set value
        assertEquals(newMaxIndex, policy.getMaxIndex(), "setMaxIndex should store the provided value and be returned by getMaxIndex.");
    }

    @Test
    @DisplayName("setMaxIndex should accept zero and negative values without throwing")
    void setMaxIndex_allowsZeroAndNegative() {
        // Zero
        policy.setMaxIndex(0);
        assertEquals(0, policy.getMaxIndex(), "setMaxIndex should allow zero as a valid value.");
        // Negative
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
        // start the policy – in the real implementation this may initialise internal state
        policy.start();
        // now set a new max index
        policy.setMaxIndex(8);
        assertEquals(8, policy.getMaxIndex(), "setMaxIndex must work even after the policy has been started.");
    }

    @ParameterizedTest(name = "[{index}] min={0}, max={1} → windowSize={2}")
    @MethodSource("provideMinMaxCombinations")
    @DisplayName("setMaxIndex together with setMinIndex influences getMaxWindowSize()")
    void setMaxIndex_andMinIndex_windowSize(int min, int max, int expectedWindowSize) {
        policy.setMinIndex(min);
        policy.setMaxIndex(max);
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
