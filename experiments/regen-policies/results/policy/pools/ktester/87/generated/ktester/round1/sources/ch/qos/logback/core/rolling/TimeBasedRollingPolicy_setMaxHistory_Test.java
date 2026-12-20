package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_setMaxHistory_Test {

    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // TimeBasedRollingPolicy has a public no‑arg constructor.
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped to release any internal resources
        // (stop() is safe to call even if start() was never invoked)
        policy.stop();
    }

    /**
     * Supplies the test data for {@link #setMaxHistoryVariousValues(int, int)}.
     *
     * The data mirrors the JSON test cases:
     * <ul>
     *   <li>Typical positive value (5)</li>
     *   <li>Zero</li>
     *   <li>UNBOUNDED_HISTORY constant (‑1)</li>
     *   <li>Maximum int value (2147483647)</li>
     *   <li>Another negative value (‑5)</li>
     * </ul>
     *
     * @return a stream of {@link Arguments}
     */
    private static Stream<Arguments> maxHistoryProvider() {
        return Stream.of(// typical positive
        Arguments.of(5, 5), // zero
        Arguments.of(0, 0), Arguments.of(ch.qos.logback.core.CoreConstants.UNBOUNDED_HISTORY, // unbounded constant
        ch.qos.logback.core.CoreConstants.UNBOUNDED_HISTORY), // max int
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // other negative
        Arguments.of(-5, -5));
    }

    @Test
    @DisplayName("setMaxHistory should store the provided value")
    void setMaxHistoryStoresValue() {
        // given
        int expected = 15;
        // when
        policy.setMaxHistory(expected);
        // then
        assertEquals(expected, policy.getMaxHistory(), "The maxHistory field should reflect the value passed to setMaxHistory");
    }

    @Test
    @DisplayName("setMaxHistory should accept UNBOUNDED_HISTORY constant")
    void setMaxHistoryAcceptsUnboundedHistory() {
        // given
        int unbounded = ch.qos.logback.core.CoreConstants.UNBOUNDED_HISTORY;
        // when
        policy.setMaxHistory(unbounded);
        // then
        assertEquals(unbounded, policy.getMaxHistory(), "The maxHistory field should be set to UNBOUNDED_HISTORY when that constant is used");
    }

    @Test
    @DisplayName("setMaxHistory should handle zero and negative values gracefully")
    void setMaxHistoryHandlesZeroAndNegative() {
        // zero
        policy.setMaxHistory(0);
        assertEquals(0, policy.getMaxHistory(), "Zero should be stored as‑is in maxHistory");
        // negative
        int negative = -5;
        policy.setMaxHistory(negative);
        assertEquals(negative, policy.getMaxHistory(), "Negative values should be stored as‑is in maxHistory");
    }

    /**
     * Parameterised test that verifies {@code setMaxHistory} stores the value
     * passed to it, regardless of whether the value is typical, zero,
     * negative, the {@code UNBOUNDED_HISTORY} constant, or the maximum int
     * value.
     *
     * @param input    the value supplied to {@code setMaxHistory}
     * @param expected the value we expect {@code getMaxHistory()} to return
     */
    @ParameterizedTest(name = "[{index}] setMaxHistory({0}) → expected {1}")
    @MethodSource("maxHistoryProvider")
    void setMaxHistoryVariousValues(int input, int expected) {
        // when
        policy.setMaxHistory(input);
        // then
        assertEquals(expected, policy.getMaxHistory(), "The maxHistory field should reflect the value passed to setMaxHistory");
    }

    /**
     * Verifies that a second call to {@code setMaxHistory} overwrites the
     * previously stored value.
     */
    @Test
    @DisplayName("setMaxHistory – overwrite previous value")
    void setMaxHistoryOverwritesPreviousValue() {
        // first assignment
        policy.setMaxHistory(10);
        // second assignment with a different value
        policy.setMaxHistory(20);
        assertEquals(20, policy.getMaxHistory(), "The last call to setMaxHistory should overwrite the earlier value");
    }

    /**
     * Verifies that calling {@code setMaxHistory} with the same value multiple
     * times leaves the stored value unchanged (idempotent behaviour).
     */
    @Test
    @DisplayName("setMaxHistory – idempotent when same value is set twice")
    void setMaxHistoryIdempotentWhenSameValue() {
        policy.setMaxHistory(5);
        // same value again
        policy.setMaxHistory(5);
        assertEquals(5, policy.getMaxHistory(), "Setting the same maxHistory value twice should leave the field unchanged");
    }
}
