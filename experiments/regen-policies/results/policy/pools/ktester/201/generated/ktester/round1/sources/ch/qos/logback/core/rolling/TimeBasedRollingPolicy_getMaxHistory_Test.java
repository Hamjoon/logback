package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_getMaxHistory_Test {

    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test in case start() was called in future extensions
        if (policy != null) {
            policy.stop();
        }
    }

    /**
     * Supplies a stream of arguments:
     * <ul>
     *   <li>description – human‑readable explanation (used in the test name).</li>
     *   <li>configurator – a {@link Consumer} that prepares the policy
     *       (sets maxHistory, optionally calls start/stop, etc.).</li>
     *   <li>expected – the value that {@code getMaxHistory()} must return.</li>
     * </ul>
     */
    static Stream<Arguments> maxHistoryProvider() {
        return Stream.of(// default – no configuration
        arguments("Default maxHistory (UNBOUNDED_HISTORY)", (Consumer<TimeBasedRollingPolicy<Object>>) p -> {
        }, CoreConstants.UNBOUNDED_HISTORY), // simple positive value
        arguments("Set maxHistory to 5", (Consumer<TimeBasedRollingPolicy<Object>>) p -> p.setMaxHistory(5), 5), // zero value
        arguments("Set maxHistory to 0", (Consumer<TimeBasedRollingPolicy<Object>>) p -> p.setMaxHistory(0), 0), // arbitrary negative value
        arguments("Set maxHistory to -10", (Consumer<TimeBasedRollingPolicy<Object>>) p -> p.setMaxHistory(-10), -10), // extreme positive int
        arguments("Set maxHistory to Integer.MAX_VALUE", (Consumer<TimeBasedRollingPolicy<Object>>) p -> p.setMaxHistory(Integer.MAX_VALUE), Integer.MAX_VALUE), // extreme negative int
        arguments("Set maxHistory to Integer.MIN_VALUE", (Consumer<TimeBasedRollingPolicy<Object>>) p -> p.setMaxHistory(Integer.MIN_VALUE), Integer.MIN_VALUE), // explicit unbounded constant
        arguments("Set maxHistory to CoreConstants.UNBOUNDED_HISTORY", (Consumer<TimeBasedRollingPolicy<Object>>) p -> p.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY), CoreConstants.UNBOUNDED_HISTORY), // two successive calls – last one wins
        arguments("Set maxHistory twice, last assignment wins", (Consumer<TimeBasedRollingPolicy<Object>>) p -> {
            p.setMaxHistory(3);
            p.setMaxHistory(7);
        }, 7), // start() should not alter the stored value
        arguments("Set maxHistory then invoke start()", (Consumer<TimeBasedRollingPolicy<Object>>) p -> {
            p.setMaxHistory(12);
            p.start();
        }, 12), // stop() should not alter the stored value
        arguments("Set maxHistory then invoke stop()", (Consumer<TimeBasedRollingPolicy<Object>>) p -> {
            p.setMaxHistory(4);
            p.stop();
        }, 4));
    }

    @Test
    void defaultMaxHistory_isUnbounded() {
        // given – a freshly constructed TimeBasedRollingPolicy
        // when – we query the max history
        int maxHistory = policy.getMaxHistory();
        // then – it should be the constant representing an unbounded history
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, maxHistory, "Default maxHistory should be UNBOUNDED_HISTORY");
    }

    @Test
    void setMaxHistory_changesReturnedValue() {
        // given – a specific max history value
        int expected = 7;
        policy.setMaxHistory(expected);
        // when – we query the max history
        int actual = policy.getMaxHistory();
        // then – the returned value should match what we set
        assertEquals(expected, actual, "getMaxHistory should return the value set via setMaxHistory");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("maxHistoryProvider")
    void getMaxHistory_variousScenarios(String description, Consumer<TimeBasedRollingPolicy<Object>> configurator, int expected) {
        // Arrange – apply the specific configuration for this scenario
        configurator.accept(policy);
        // Act – retrieve the value
        int actual = policy.getMaxHistory();
        // Assert – ensure the getter reflects the expected state
        assertEquals(expected, actual, description);
    }
}
