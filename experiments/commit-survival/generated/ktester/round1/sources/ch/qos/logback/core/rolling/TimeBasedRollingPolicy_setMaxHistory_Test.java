package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static ch.qos.logback.core.CoreConstants.UNBOUNDED_HISTORY;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_setMaxHistory_Test {

    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test contamination.
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to release any background threads
        // that might have been started by the policy (e.g., compression or cleanup futures).
        if (policy != null) {
            policy.stop();
        }
    }

    /**
     * Provides a stream of arguments for {@link #setMaxHistory_variousValues(int, int)}.
     *
     * Each argument pair corresponds to one test case from the supplied JSON.
     */
    private static Stream<Arguments> provideSetMaxHistoryValues() {
        return Stream.of(// Typical positive value
        Arguments.of(5, 5), // Zero – “no history” according to Logback semantics
        Arguments.of(0, 0), // Negative value commonly used as UNBOUNDED_HISTORY (-1)
        Arguments.of(-1, -1), // Maximum int value
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // Arbitrary negative value
        Arguments.of(-999, -999), // Smallest positive value
        Arguments.of(1, 1), // Typical large positive value
        Arguments.of(1000, 1000), // Value just below Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE - 1, Integer.MAX_VALUE - 1), // Another negative value
        Arguments.of(-2, -2), // Integer.MIN_VALUE
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void setMaxHistory_updatesValue() {
        // given
        int expected = 7;
        // when
        policy.setMaxHistory(expected);
        // then
        assertEquals(expected, policy.getMaxHistory(), "setMaxHistory should update the internal maxHistory field");
    }

    @Test
    void setMaxHistory_allowsZero() {
        // given
        // zero means “no history” according to Logback semantics
        int expected = 0;
        // when
        policy.setMaxHistory(expected);
        // then
        assertEquals(expected, policy.getMaxHistory(), "setMaxHistory should accept zero as a valid value");
    }

    @Test
    void setMaxHistory_allowsNegative_unboundedHistoryConstant() {
        // given
        // typically -1
        int expected = UNBOUNDED_HISTORY;
        // when
        policy.setMaxHistory(expected);
        // then
        assertEquals(expected, policy.getMaxHistory(), "setMaxHistory should accept the UNBOUNDED_HISTORY constant");
    }

    /**
     * Parameterized test that exercises {@code setMaxHistory} with a wide range of
     * integer values, including positive, zero, negative and extreme values.
     *
     * @param input    the value passed to {@code setMaxHistory}
     * @param expected the value we expect {@code getMaxHistory} to return
     */
    @ParameterizedTest(name = "[{index}] setMaxHistory({0}) → getMaxHistory() == {1}")
    @MethodSource("provideSetMaxHistoryValues")
    void setMaxHistory_variousValues(int input, int expected) {
        // when
        policy.setMaxHistory(input);
        // then
        assertEquals(expected, policy.getMaxHistory(), () -> "After calling setMaxHistory(" + input + "), getMaxHistory() should return " + expected);
    }

    /**
     * Test that multiple successive calls to {@code setMaxHistory} overwrite the
     * previous value.
     */
    @Test
    void setMaxHistory_multipleSuccessiveCalls() {
        // first call
        policy.setMaxHistory(5);
        assertEquals(5, policy.getMaxHistory(), "First call should store value 5");
        // second call – should replace the previous value
        policy.setMaxHistory(10);
        assertEquals(10, policy.getMaxHistory(), "Second call should overwrite previous value and store 10");
    }
}
