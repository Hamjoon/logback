package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class TimeBasedRollingPolicy_isCleanHistoryOnStart_Test {

    /**
     * Instance under test.
     */
    private TimeBasedRollingPolicy<String> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh, spied instance for each test.
        TimeBasedRollingPolicy<String> real = new TimeBasedRollingPolicy<>();
        policy = Mockito.spy(real);
        // Stub lifecycle methods – we only care about the flag, not the
        // internal start/stop implementation.
        Mockito.doNothing().when(policy).start();
        Mockito.doNothing().when(policy).stop();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make the test intent explicit.
        policy = null;
    }

    /**
     * Provides a stream of test scenarios for the
     * {@code isCleanHistoryOnStart persistence and interaction} group.
     *
     * Each {@link Consumer} receives the spied {@code policy} and performs
     * a series of configuration calls (setters, start, stop, etc.).
     * After the consumer has been applied, the test asserts that the
     * flag value matches the expected outcome.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> providePersistenceAndInteractionCases() {
        // Mock objects needed for a few scenarios
        TimeBasedFileNamingAndTriggeringPolicy<String> mockNamingPolicy = Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        FileSize fiveMeg = FileSize.valueOf("5MB");
        return Stream.of(// 1. set true → start() → expect true
        Arguments.of((Consumer<TimeBasedRollingPolicy<String>>) p -> {
            p.setCleanHistoryOnStart(true);
            p.start();
        }, true, "After setCleanHistoryOnStart(true) and start(), flag stays true"), // 2. set true → set false → expect false
        Arguments.of((Consumer<TimeBasedRollingPolicy<String>>) p -> {
            p.setCleanHistoryOnStart(true);
            p.setCleanHistoryOnStart(false);
        }, false, "Toggle flag true then false, final value should be false"), // 3. set true → stop() → expect true
        Arguments.of((Consumer<TimeBasedRollingPolicy<String>>) p -> {
            p.setCleanHistoryOnStart(true);
            p.stop();
        }, true, "After setCleanHistoryOnStart(true) and stop(), flag stays true"), // 4. setMaxHistory(7) only → expect false
        Arguments.of((Consumer<TimeBasedRollingPolicy<String>>) p -> p.setMaxHistory(7), false, "Configuring maxHistory should not affect cleanHistoryOnStart"), // 5. setTotalSizeCap(5MB) only → expect false
        Arguments.of((Consumer<TimeBasedRollingPolicy<String>>) p -> p.setTotalSizeCap(fiveMeg), false, "Configuring totalSizeCap should not affect cleanHistoryOnStart"), // 6. set custom TimeBasedFileNamingAndTriggeringPolicy → expect false
        Arguments.of((Consumer<TimeBasedRollingPolicy<String>>) p -> p.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy), false, "Assigning a custom naming policy should not affect cleanHistoryOnStart"), // 7. set true twice → expect true (idempotent)
        Arguments.of((Consumer<TimeBasedRollingPolicy<String>>) p -> {
            p.setCleanHistoryOnStart(true);
            p.setCleanHistoryOnStart(true);
        }, true, "Repeated setCleanHistoryOnStart(true) calls are idempotent"), // 8. set false twice → expect false (idempotent)
        Arguments.of((Consumer<TimeBasedRollingPolicy<String>>) p -> {
            p.setCleanHistoryOnStart(false);
            p.setCleanHistoryOnStart(false);
        }, false, "Repeated setCleanHistoryOnStart(false) calls are idempotent"));
    }

    @Test
    @DisplayName("Default cleanHistoryOnStart should be false")
    void defaultCleanHistoryOnStartIsFalse() {
        // given – a newly created TimeBasedRollingPolicy (handled in @BeforeEach)
        // when
        boolean result = policy.isCleanHistoryOnStart();
        // then
        assertFalse(result, "cleanHistoryOnStart should be false by default");
    }

    @Test
    @DisplayName("Setting cleanHistoryOnStart to true should be reflected by the getter")
    void setCleanHistoryOnStartTrue() {
        // given
        policy.setCleanHistoryOnStart(true);
        // when
        boolean result = policy.isCleanHistoryOnStart();
        // then
        assertTrue(result, "cleanHistoryOnStart should be true after setting it to true");
    }

    @Test
    @DisplayName("Setting cleanHistoryOnStart to false after true should revert the flag")
    void setCleanHistoryOnStartFalseAfterTrue() {
        // given
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart(), "pre‑condition: flag should be true");
        // when
        policy.setCleanHistoryOnStart(false);
        boolean result = policy.isCleanHistoryOnStart();
        // then
        assertFalse(result, "cleanHistoryOnStart should be false after resetting it to false");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("providePersistenceAndInteractionCases")
    @DisplayName("isCleanHistoryOnStart persistence and interaction scenarios")
    void testCleanHistoryOnStartPersistenceAndInteraction(Consumer<TimeBasedRollingPolicy<String>> configurator, boolean expected, String description) {
        // Apply the scenario-specific configuration to the spied policy.
        configurator.accept(policy);
        // Verify the flag matches the expectation.
        assertEquals(expected, policy.isCleanHistoryOnStart(), () -> "Unexpected cleanHistoryOnStart value: " + description);
    }
}
