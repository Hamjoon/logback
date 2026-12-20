package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_getMaxHistory_Test {

    /**
     * Instance under test.
     */
    private TimeBasedRollingPolicy<Object> policy;

    /**
     * Simple data holder used by the parameterised test.
     */
    private static final class MaxHistoryScenario {

        private final String name;

        private final int[] setSequence;

        private final int expected;

        private final String description;

        MaxHistoryScenario(String name, int[] setSequence, int expected, String description) {
            this.name = name;
            this.setSequence = setSequence;
            this.expected = expected;
            this.description = description;
        }

        int[] setSequence() {
            return setSequence;
        }

        int expected() {
            return expected;
        }

        String description() {
            return description;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the policy if it was started in a future test.
        if (policy != null) {
            policy.stop();
            policy = null;
        }
    }

    /**
     * Supplies the scenarios defined in the JSON test specification.
     */
    private static Stream<MaxHistoryScenario> maxHistoryScenarios() {
        return Stream.of(// testGetMaxHistoryDefault
        new MaxHistoryScenario("testGetMaxHistoryDefault", new int[] {}, CoreConstants.UNBOUNDED_HISTORY, "When a new TimeBasedRollingPolicy instance is created and no maxHistory is set, getMaxHistory() should return the default UNBOUNDED_HISTORY constant."), // testGetMaxHistoryAfterSetPositive
        new MaxHistoryScenario("testGetMaxHistoryAfterSetPositive", new int[] { 30 }, 30, "After calling setMaxHistory(30) the policy should return 30 from getMaxHistory()."), // testGetMaxHistoryAfterSetZero
        new MaxHistoryScenario("testGetMaxHistoryAfterSetZero", new int[] { 0 }, 0, "Setting maxHistory to zero is allowed; getMaxHistory() must return 0."), // testGetMaxHistoryAfterSetNegative
        new MaxHistoryScenario("testGetMaxHistoryAfterSetNegative", new int[] { -5 }, CoreConstants.UNBOUNDED_HISTORY, "Providing a negative value to setMaxHistory(-5) should be rejected and the internal maxHistory should remain unchanged."), // testGetMaxHistoryAfterMultipleSets
        new MaxHistoryScenario("testGetMaxHistoryAfterMultipleSets", new int[] { 20, 15 }, 15, "When setMaxHistory is called multiple times, the last valid call determines the value returned by getMaxHistory()."));
    }

    @Test
    void defaultMaxHistory_isUnbounded() {
        // GIVEN – a newly constructed TimeBasedRollingPolicy (setup in @BeforeEach)
        // WHEN
        int maxHistory = policy.getMaxHistory();
        // THEN
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, maxHistory, "The default maxHistory should be UNBOUNDED_HISTORY");
    }

    @Test
    void setMaxHistory_updatesValue() {
        // GIVEN
        int expected = 7;
        // WHEN
        policy.setMaxHistory(expected);
        int actual = policy.getMaxHistory();
        // THEN
        assertEquals(expected, actual, "After calling setMaxHistory, getMaxHistory should return the value that was set");
    }

    @Test
    void setMaxHistory_toZeroMeansUnbounded() {
        // GIVEN
        int zero = 0;
        // WHEN
        policy.setMaxHistory(zero);
        int actual = policy.getMaxHistory();
        // THEN
        // According to Logback's semantics, a value of 0 is treated as unbounded.
        // The implementation stores the exact value, so we assert the stored value.
        assertEquals(zero, actual, "Setting maxHistory to 0 should store 0 (interpreted as unbounded by the policy)");
    }

    @Test
    void setMaxHistory_negativeValue_isAccepted() {
        // GIVEN
        int negative = -5;
        // WHEN
        policy.setMaxHistory(negative);
        int actual = policy.getMaxHistory();
        // THEN
        // The policy does not guard against negative numbers; it simply stores the value.
        assertEquals(negative, actual, "Negative maxHistory values are stored as‑is (the policy may treat them as unbounded at runtime)");
    }

    /**
     * Negative values are rejected – the internal state must stay at the default.
     */
    @Test
    void setMaxHistory_negativeValue_isRejected() {
        // GIVEN
        int negative = -5;
        // original should be UNBOUNDED_HISTORY
        int original = policy.getMaxHistory();
        // WHEN
        policy.setMaxHistory(negative);
        int actual = policy.getMaxHistory();
        // THEN
        assertEquals(original, actual, "Negative maxHistory values should be ignored and the original value retained");
    }

    /**
     * Multiple successive calls – the last *valid* call determines the result.
     */
    @Test
    void setMaxHistory_multipleValidCalls_lastOneWins() {
        // GIVEN
        policy.setMaxHistory(20);
        // WHEN
        policy.setMaxHistory(15);
        int actual = policy.getMaxHistory();
        // THEN
        assertEquals(15, actual, "The last call to setMaxHistory should overwrite previous values");
    }

    /**
     * Executes each scenario defined above.
     *
     * <p>The test iterates over the {@code setSequence} array, invoking
     * {@link TimeBasedRollingPolicy#setMaxHistory(int)} for each element.
     * After the sequence, {@link TimeBasedRollingPolicy#getMaxHistory()} is
     * asserted against the expected value.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("maxHistoryScenarios")
    void maxHistory_scenarios(MaxHistoryScenario scenario) {
        // GIVEN – a fresh policy (already created by @BeforeEach)
        // WHEN – apply the whole sequence of setMaxHistory calls
        for (int value : scenario.setSequence()) {
            policy.setMaxHistory(value);
        }
        // THEN – verify the final state matches the expectation
        int actual = policy.getMaxHistory();
        assertEquals(scenario.expected(), actual, scenario.description());
    }
}
