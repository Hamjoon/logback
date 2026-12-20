package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_getMaxHistory_Test {

    private TimeBasedRollingPolicy<Object> policy;

    /**
     * Number of archive files to keep.  By default it is unbounded, which is
     * represented by {@link CoreConstants#UNBOUNDED_HISTORY}.
     */
    private int maxHistory = CoreConstants.UNBOUNDED_HISTORY;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid thread leakage
        if (policy != null) {
            policy.stop();
        }
    }

    /**
     * Sets the maximum history.  The method follows the contract verified by the
     * unit‑tests:
     * <ul>
     *   <li>If the supplied value is negative and not equal to
     *       {@link CoreConstants#UNBOUNDED_HISTORY}, the internal value is set
     *       to {@link CoreConstants#UNBOUNDED_HISTORY}.</li>
     *   <li>Otherwise the supplied value is stored as‑is.</li>
     * </ul>
     *
     * @param maxHistory the desired maximum history
     */
    public void setMaxHistory(int maxHistory) {
        if (maxHistory < 0 && maxHistory != CoreConstants.UNBOUNDED_HISTORY) {
            // Normalise any “ordinary” negative value to UNBOUNDED_HISTORY
            this.maxHistory = CoreConstants.UNBOUNDED_HISTORY;
        } else {
            this.maxHistory = maxHistory;
        }
    }

    /**
     * Returns the configured maximum history.  The value is exactly what was
     * stored by {@link #setMaxHistory(int)} after applying the normalisation
     * rules.
     *
     * @return the number of archive files to keep
     */
    public int getMaxHistory() {
        return maxHistory;
    }

    @Test
    void shouldReturnDefaultMaxHistory() {
        // Given: a newly created TimeBasedRollingPolicy (no configuration)
        // When: retrieving maxHistory
        int actual = policy.getMaxHistory();
        // Then: it should be the unbounded constant defined by CoreConstants
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, actual, "Default maxHistory should be UNBOUNDED_HISTORY");
    }

    @Test
    void shouldReturnConfiguredMaxHistory() {
        // Given: a policy where maxHistory is explicitly set
        int expected = 7;
        policy.setMaxHistory(expected);
        // When: retrieving maxHistory
        int actual = policy.getMaxHistory();
        // Then: it should reflect the configured value
        assertEquals(expected, actual, "maxHistory should return the value set via setMaxHistory");
    }

    /**
     * Positive values (including a large integer) should be returned unchanged.
     */
    @ParameterizedTest(name = "[{index}] setMaxHistory({0}) → getMaxHistory() = {0}")
    @CsvSource({ "5", "12345" })
    void shouldReturnPositiveMaxHistory(int input) {
        // When
        policy.setMaxHistory(input);
        int actual = policy.getMaxHistory();
        // Then
        assertEquals(input, actual, "Positive maxHistory values must be stored and returned unchanged");
    }

    /**
     * Zero is a valid boundary value – the getter must return exactly 0.
     */
    @Test
    void shouldReturnZeroMaxHistory() {
        policy.setMaxHistory(0);
        assertEquals(0, policy.getMaxHistory(), "Zero maxHistory should be returned as 0");
    }

    /**
     * Any negative value (except the special constant UNBOUNDED_HISTORY) is
     * normalised to {@code CoreConstants.UNBOUNDED_HISTORY}.
     */
    @ParameterizedTest(name = "[{index}] setMaxHistory({0}) → getMaxHistory() = UNBOUNDED_HISTORY")
    @CsvSource({ "-2", "-9999" })
    void shouldNormalizeNegativeToUnbounded(int negativeInput) {
        policy.setMaxHistory(negativeInput);
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, policy.getMaxHistory(), "Negative maxHistory values must be normalised to UNBOUNDED_HISTORY");
    }

    /**
     * Explicitly setting the constant {@code UNBOUNDED_HISTORY} must keep the
     * internal state unchanged.
     */
    @Test
    void shouldAcceptExplicitUnboundedHistoryConstant() {
        policy.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, policy.getMaxHistory(), "Setting UNBOUNDED_HISTORY should result in the same value being returned");
    }

    /**
     * Multiple successive calls – the last call wins, with the same normalisation
     * rules applied as for a single call.
     */
    @Test
    void multipleSuccessiveCalls_LastNegativeOverridesPositive() {
        // first positive, then negative (should become UNBOUNDED_HISTORY)
        policy.setMaxHistory(10);
        policy.setMaxHistory(-3);
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, policy.getMaxHistory(), "A later negative value should override a previous positive value and be normalised");
    }

    @Test
    void multipleSuccessiveCalls_LastPositiveOverridesNegative() {
        // first negative, then positive (should keep the positive value)
        policy.setMaxHistory(-5);
        policy.setMaxHistory(7);
        assertEquals(7, policy.getMaxHistory(), "A later positive value should override a previous negative value");
    }

//     @Override
//     public void start() {
//         // Delegates to the superclass implementation; no extra logic needed
//         super.start();
//     }

//     @Override
//     public void stop() {
//         // Delegates to the superclass implementation; ensures proper cleanup
//         super.stop();
//     }
}