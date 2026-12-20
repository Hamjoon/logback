package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_setCleanHistoryOnStart_Test {

    private TimeBasedRollingPolicy<Object> policy;

//     private LoggerContext loggerContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ContextBase and associate it with the policy.
        loggerContext = new ContextBase();
        policy = new TimeBasedRollingPolicy<>();
        policy.setContext(loggerContext);
        // The rolling policy needs a file name pattern before it can be started.
        // A simple pattern with a valid date token is sufficient for the purposes of these tests.
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid thread leakage.
        if (policy != null) {
            policy.stop();
        }
        // Shut down the ContextBase as well.
        if (loggerContext != null) {
            loggerContext.stop();
        }
    }

    private static Stream<Arguments> singleValueProvider() {
        return Stream.of(// true → true
        Arguments.of(true, true), // false → false
        Arguments.of(false, false));
    }

    private static Stream<Arguments> sequentialCallsProvider() {
        return Stream.of(// true then false → false
        Arguments.of(new boolean[] { true, false }, false), // false then true → true
        Arguments.of(new boolean[] { false, true }, true), // true, true → true (idempotent true)
        Arguments.of(new boolean[] { true, true }, true), // false, false → false (idempotent false)
        Arguments.of(new boolean[] { false, false }, false));
    }

    @Test
    void defaultCleanHistoryOnStartShouldBeFalse() {
        // Given – a newly created policy (setup in @BeforeEach)
        // When – we query the flag without having called the setter
        boolean actual = policy.isCleanHistoryOnStart();
        // Then – the default must be false
        assertFalse(actual, "cleanHistoryOnStart should be false by default");
    }

    @Test
    void setCleanHistoryOnStartTrueShouldUpdateFlag() {
        // Given
        assertFalse(policy.isCleanHistoryOnStart(), "pre‑condition: flag should start as false");
        // When
        policy.setCleanHistoryOnStart(true);
        // Then
        assertTrue(policy.isCleanHistoryOnStart(), "cleanHistoryOnStart should be true after invoking setCleanHistoryOnStart(true)");
    }

    @Test
    void setCleanHistoryOnStartFalseShouldUpdateFlag() {
        // Given
        // set true first to ensure change
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart(), "pre‑condition: flag should be true after previous set");
        // When
        policy.setCleanHistoryOnStart(false);
        // Then
        assertFalse(policy.isCleanHistoryOnStart(), "cleanHistoryOnStart should be false after invoking setCleanHistoryOnStart(false)");
    }

    /* --------------------------------------------------------------
     *  Simple single‑value setter tests (group: setCleanHistoryOnStart)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "setCleanHistoryOnStart({0}) → isCleanHistoryOnStart() == {1}")
    @MethodSource("singleValueProvider")
    void setCleanHistoryOnStartSingleValue(boolean input, boolean expected) {
        // When
        policy.setCleanHistoryOnStart(input);
        // Then
        assertEquals(expected, policy.isCleanHistoryOnStart(), "After setCleanHistoryOnStart(" + input + ") the flag should be " + expected);
    }

    /* --------------------------------------------------------------
     *  Sequential calls – the last call wins (group: setCleanHistoryOnStart)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "sequence {0} → final flag {1}")
    @MethodSource("sequentialCallsProvider")
    void setCleanHistoryOnStartSequentialCalls(boolean[] sequence, boolean expected) {
        // Apply each value in order
        for (boolean value : sequence) {
            policy.setCleanHistoryOnStart(value);
        }
        // Verify the final state
        assertEquals(expected, policy.isCleanHistoryOnStart(), "After sequence " + java.util.Arrays.toString(sequence) + " the flag should be " + expected);
    }

    /* --------------------------------------------------------------
     *  Interaction with start() and stop()
     * -------------------------------------------------------------- */
    @Test
    void startDoesNotChangeDefaultFlag() {
        // Given – freshly created policy (default false)
        assertFalse(policy.isCleanHistoryOnStart(), "Pre‑condition: default flag must be false");
        // When – start() is invoked
        policy.start();
        // Then – flag remains false
        assertFalse(policy.isCleanHistoryOnStart(), "Calling start() must not modify cleanHistoryOnStart");
    }

    @Test
    void canChangeFlagAfterPolicyHasStarted() {
        // When – start the policy first
        policy.start();
        // Then – flag is still false
        assertFalse(policy.isCleanHistoryOnStart(), "Flag should still be false after start()");
        // When – set the flag to true after start
        policy.setCleanHistoryOnStart(true);
        // Then – the flag reflects the new value
        assertTrue(policy.isCleanHistoryOnStart(), "Flag must be true after setCleanHistoryOnStart(true) post‑start");
    }

    @Test
    void stopDoesNotResetCleanHistoryOnStartFlag() {
        // Given – set flag to true
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart(), "Pre‑condition: flag should be true before stop()");
        // When – stop the policy
        policy.stop();
        // Then – flag remains true
        assertTrue(policy.isCleanHistoryOnStart(), "Calling stop() must not reset cleanHistoryOnStart");
    }
}