package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_setMaxHistory_Test {

    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to release any internal resources
        if (policy != null) {
            policy.stop();
        }
    }

    @Test
    void setMaxHistory_positiveValue_isReflectedByGetter() {
        // given
        int expected = 7;
        // when
        policy.setMaxHistory(expected);
        // then
        assertEquals(expected, policy.getMaxHistory(), "The maxHistory value set should be returned by getMaxHistory()");
    }

    @Test
    void setMaxHistory_zero_isReflectedByGetter() {
        // given
        int expected = 0;
        // when
        policy.setMaxHistory(expected);
        // then
        assertEquals(expected, policy.getMaxHistory(), "Zero maxHistory should be stored and returned correctly");
    }

    @Test
    void setMaxHistory_unboundedConstant_isReflectedByGetter() {
        // given
        // typically -1
        int expected = CoreConstants.UNBOUNDED_HISTORY;
        // when
        policy.setMaxHistory(expected);
        // then
        assertEquals(expected, policy.getMaxHistory(), "UNBOUNDED_HISTORY constant should be stored and returned correctly");
    }

    /**
     * Parameterized test covering a comprehensive set of integer edge cases:
     * <ul>
     *   <li>Typical positive value (5)</li>
     *   <li>Zero</li>
     *   <li>Negative value (-1)</li>
     *   <li>Maximum {@code int} value (2147483647)</li>
     *   <li>Minimum {@code int} value (-2147483648)</li>
     * </ul>
     *
     * The method under test does not perform validation, so each supplied
     * value should be reflected exactly by the getter.
     */
    @ParameterizedTest(name = "[{index}] maxHistory={0}")
    @CsvSource({ "5,5", "0,0", "-1,-1", "2147483647,2147483647", "-2147483648,-2147483648" })
    void setMaxHistory_variousValues_isReflectedByGetter(int input, int expected) {
        // when
        policy.setMaxHistory(input);
        // then
        assertEquals(expected, policy.getMaxHistory(), () -> "setMaxHistory(" + input + ") should be reflected by getMaxHistory()");
    }
}