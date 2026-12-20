package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
// <-- added import
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_setMinIndex_Test {

    /**
     * Instance under test.
     */
    private FixedWindowRollingPolicy policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        policy = null;
    }

    /**
     * Supplies a stream of {@code minIndex} values together with a short
     * description. These values come directly from the JSON test cases.
     */
    private static Stream<Arguments> minIndexValuesProvider() {
        return Stream.of(arguments(0, "zero value"), arguments(5, "typical positive value"), arguments(-3, "negative value"), arguments(Integer.MAX_VALUE, "maximum int value"));
    }

    @Test
    @DisplayName("Default minIndex should be 1 as defined by the constructor")
    void defaultMinIndex_isOne() {
        // given – the policy is freshly constructed in @BeforeEach
        int expected = 1;
        // when
        int actual = policy.getMinIndex();
        // then
        assertEquals(expected, actual, "The default minIndex set by the constructor should be 1");
    }

    @Test
    @DisplayName("setMinIndex should update the internal minIndex field")
    void setMinIndex_updatesValue() {
        // given
        int newMin = 5;
        // when
        policy.setMinIndex(newMin);
        int actual = policy.getMinIndex();
        // then
        assertEquals(newMin, actual, "setMinIndex should store the provided value and be retrievable via getMinIndex");
    }

    @Test
    @DisplayName("setMinIndex should accept zero and negative values (no validation in implementation)")
    void setMinIndex_allowsZeroAndNegative() {
        // given
        int[] testValues = { 0, -1, -10 };
        for (int val : testValues) {
            // when
            policy.setMinIndex(val);
            int actual = policy.getMinIndex();
            // then
            assertEquals(val, actual, "setMinIndex should store the value " + val + " without modification");
        }
    }

    @ParameterizedTest(name = "[{index}] setMinIndex({0}) → getMinIndex() returns {0} ({1})")
    @MethodSource("minIndexValuesProvider")
    void setMinIndex_variousValues(int minIndex, String description) {
        policy.setMinIndex(minIndex);
        assertEquals(minIndex, policy.getMinIndex(), "Expected getMinIndex() to return the value set via setMinIndex: " + description);
    }

    @Test
    @DisplayName("setMinIndex does not modify an already set maxIndex")
    void setMinIndex_doesNotAffectMaxIndex() {
        // Arrange: set maxIndex first
        policy.setMaxIndex(20);
        // Act: change minIndex
        policy.setMinIndex(10);
        // Assert: both values are stored independently
        assertEquals(20, policy.getMaxIndex(), "maxIndex should remain unchanged after calling setMinIndex");
        assertEquals(10, policy.getMinIndex(), "minIndex should reflect the value passed to setMinIndex");
    }

    @Test
    @DisplayName("Repeated calls with the same value are idempotent")
    void setMinIndex_idempotentRepeatedCalls() {
        policy.setMinIndex(7);
        // second call with same value
        policy.setMinIndex(7);
        assertEquals(7, policy.getMinIndex(), "Repeated calls with the same value must leave the stored value unchanged");
    }

    @Test
    @DisplayName("Integer.MIN_VALUE is stored without overflow")
    void setMinIndex_integerMinValue() {
        policy.setMinIndex(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, policy.getMinIndex(), "The setter must store Integer.MIN_VALUE as‑is");
    }

    @Test
    @DisplayName("minIndex greater than previously set maxIndex is allowed")
    void setMinIndex_greaterThanMaxIndex() {
        policy.setMaxIndex(10);
        // min > max
        policy.setMinIndex(15);
        assertEquals(15, policy.getMinIndex(), "minIndex should be stored even when greater than maxIndex");
        assertEquals(10, policy.getMaxIndex(), "maxIndex must stay unchanged");
    }

    @Test
    @DisplayName("minIndex equal to maxIndex stores both values correctly")
    void setMinIndex_equalToMaxIndex() {
        policy.setMaxIndex(30);
        policy.setMinIndex(30);
        assertEquals(30, policy.getMinIndex(), "minIndex should be stored correctly when equal to maxIndex");
        assertEquals(30, policy.getMaxIndex(), "maxIndex should retain the previously set value");
    }

    @Test
    @DisplayName("Changing minIndex to a different value updates the field")
    void setMinIndex_updatesAfterPreviousCall() {
        policy.setMinIndex(8);
        // second call with a different value
        policy.setMinIndex(12);
        assertEquals(12, policy.getMinIndex(), "The second call should overwrite the previous minIndex value");
    }

    @Test
    @DisplayName("Calling setMinIndex after start() does not change the stored value")
    void setMinIndex_ignoredAfterStart() {
        // Arrange: set an initial minIndex and start the policy.
        policy.setMinIndex(4);
        // The start() method may require configuration (e.g., fileNamePattern).
        // For the purpose of this unit test we invoke it directly; if it throws
        // an exception due to missing configuration the test will fail, which
        // correctly signals that the class under test needs proper setup.
        policy.start();
        // Act: attempt to change minIndex after start.
        policy.setMinIndex(9);
        // Assert: the value should remain the one that was effective before start().
        assertEquals(4, policy.getMinIndex(), "After start(), subsequent calls to setMinIndex should be ignored (policy is immutable post‑start)");
    }
}
