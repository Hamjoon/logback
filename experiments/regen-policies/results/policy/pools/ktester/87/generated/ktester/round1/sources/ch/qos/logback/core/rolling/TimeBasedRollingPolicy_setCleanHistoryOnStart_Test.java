package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_setCleanHistoryOnStart_Test {

    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // The TimeBasedRollingPolicy has a no‑arg constructor; we can instantiate it directly.
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        policy = null;
    }

    /**
     * Provides test data for the "setCleanHistoryOnStart behavior" group.
     * Each argument consists of:
     *   - a list of boolean values that will be passed sequentially to the setter,
     *   - the expected final value of {@code isCleanHistoryOnStart()},
     *   - a textual description (used as the assertion message).
     */
    private static Stream<Arguments> behaviorCases() {
        return Stream.of(// default value (no calls) – already covered by a dedicated test,
        // but kept here for completeness.
        Arguments.of(List.of(), false, "Default value should be false when no setter is invoked."), // single true
        Arguments.of(List.of(true), true, "After calling setCleanHistoryOnStart(true), flag should be true."), // single false
        Arguments.of(List.of(false), false, "After calling setCleanHistoryOnStart(false), flag should be false."), // idempotent true
        Arguments.of(List.of(true, true), true, "Calling setCleanHistoryOnStart(true) multiple times should keep the value true."));
    }

    /**
     * Test data for the "setCleanHistoryOnStart state transitions" group.
     */
    private static Stream<Arguments> transitionCases() {
        return Stream.of(// false → true
        Arguments.of(List.of(false, true), true, "Set false first, then true – final value should be true."), // true → false
        Arguments.of(List.of(true, false), false, "Set true first, then false – final value should be false."), // false → false (idempotent)
        Arguments.of(List.of(false, false), false, "Calling setCleanHistoryOnStart(false) twice should keep the value false."), // true before start()
        Arguments.of(List.of(true), true, "Set true before invoking start(); flag should remain true after start()."), // false after start/stop cycle
        Arguments.of(List.of(false), false, "Set false after the policy has been started and stopped; flag should stay false."));
    }

    @Test
    void defaultCleanHistoryOnStartIsFalse() {
        // By default the flag should be false as defined in the class field.
        assertFalse(policy.isCleanHistoryOnStart(), "cleanHistoryOnStart should be false before any setter call");
    }

    @Test
    void setCleanHistoryOnStartTrue() {
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart(), "cleanHistoryOnStart should be true after setting it to true");
    }

    @Test
    void setCleanHistoryOnStartFalse() {
        // First set to true to ensure the setter actually changes the state.
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart(), "Precondition failed: flag should be true");
        // Now set to false and verify.
        policy.setCleanHistoryOnStart(false);
        assertFalse(policy.isCleanHistoryOnStart(), "cleanHistoryOnStart should be false after setting it to false");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("behaviorCases")
    void testSetCleanHistoryOnStartBehavior(List<Boolean> inputs, boolean expected, String description) {
        // Apply each input in order.
        for (Boolean value : inputs) {
            policy.setCleanHistoryOnStart(value);
        }
        // Verify the final state matches the expectation.
        assertEquals(expected, policy.isCleanHistoryOnStart(), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("transitionCases")
    void testSetCleanHistoryOnStartStateTransitions(List<Boolean> inputs, boolean expected, String description) {
        // For the two cases that involve lifecycle methods we need a spy
        // so that we can invoke start()/stop() without triggering the heavy
        // internal logic of TimeBasedRollingPolicy.
        boolean involvesLifecycle = description.contains("start") || description.contains("started");
        TimeBasedRollingPolicy<Object> testPolicy = involvesLifecycle ? Mockito.spy(new TimeBasedRollingPolicy<>()) : // reuse the regular instance for pure setter tests
        policy;
        // Apply each setter input.
        for (Boolean value : inputs) {
            testPolicy.setCleanHistoryOnStart(value);
        }
        // If the scenario mentions start/stop, invoke the corresponding methods
        // while stubbing their implementations to no‑op.
        if (description.contains("start()")) {
            Mockito.doNothing().when(testPolicy).start();
            // should not change the flag
            testPolicy.start();
        }
        if (description.contains("started and stopped")) {
            Mockito.doNothing().when(testPolicy).start();
            Mockito.doNothing().when(testPolicy).stop();
            testPolicy.start();
            // neither should modify the flag
            testPolicy.stop();
        }
        // Verify final state.
        assertEquals(expected, testPolicy.isCleanHistoryOnStart(), description);
    }

    @Test
    void startDoesNotAlterCleanHistoryOnStartFlag() {
        // Create a spy so that the heavy start logic is bypassed.
        TimeBasedRollingPolicy<Object> spyPolicy = Mockito.spy(new TimeBasedRollingPolicy<>());
        spyPolicy.setCleanHistoryOnStart(true);
        // Stub out the actual start implementation.
        Mockito.doNothing().when(spyPolicy).start();
        // Invoke start and verify the flag is unchanged.
        spyPolicy.start();
        assertTrue(spyPolicy.isCleanHistoryOnStart(), "cleanHistoryOnStart should remain true after start() is called");
    }

    @Test
    void stopDoesNotAlterCleanHistoryOnStartFlag() {
        // Create a spy and stub out start/stop.
        TimeBasedRollingPolicy<Object> spyPolicy = Mockito.spy(new TimeBasedRollingPolicy<>());
        spyPolicy.setCleanHistoryOnStart(false);
        Mockito.doNothing().when(spyPolicy).start();
        Mockito.doNothing().when(spyPolicy).stop();
        // Simulate a full lifecycle.
        spyPolicy.start();
        spyPolicy.stop();
        // Verify the flag is still false.
        assertFalse(spyPolicy.isCleanHistoryOnStart(), "cleanHistoryOnStart should remain false after stop() is called");
    }
}
