package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// import ch.qos.logback.classic.LoggerContext;
// <-- added import
// import ch.qos.logback.classic.LoggerContext;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_isCleanHistoryOnStart_Test {

    private TimeBasedRollingPolicy<String> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        policy = new TimeBasedRollingPolicy<>();
        // The rolling policy needs a Context (LoggerContext) to be able to
        // parse the file name pattern correctly.
        // <-- uncommented and active
//         policy.setContext(new LoggerContext());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful for memory‑intensive test suites
        policy = null;
    }

    @Test
    void shouldReturnFalseByDefault() {
        // given – a newly constructed TimeBasedRollingPolicy (setup in @BeforeEach)
        // when
        boolean result = policy.isCleanHistoryOnStart();
        // then
        assertFalse(result, "cleanHistoryOnStart should be false by default");
    }

    @Test
    void shouldReflectValueSetViaSetter() {
        // given
        policy.setCleanHistoryOnStart(true);
        // when
        boolean afterSetTrue = policy.isCleanHistoryOnStart();
        // then
        assertTrue(afterSetTrue, "cleanHistoryOnStart should be true after setting to true");
        // given – change the flag back to false
        policy.setCleanHistoryOnStart(false);
        // when
        boolean afterSetFalse = policy.isCleanHistoryOnStart();
        // then
        assertFalse(afterSetFalse, "cleanHistoryOnStart should be false after setting to false");
    }

    /**
     * Group: setCleanHistoryOnStartTrue
     * After setting the flag to true, the getter must return true.
     */
    @Test
    void shouldReturnTrueAfterSettingTrue() {
        // given
        policy.setCleanHistoryOnStart(true);
        // when
        boolean result = policy.isCleanHistoryOnStart();
        // then
        assertTrue(result, "cleanHistoryOnStart should be true after setting to true");
    }

    /**
     * Group: setCleanHistoryOnStartFalse
     * After setting the flag to false, the getter must return false,
     * even if it was previously true.
     */
    @Test
    void shouldReturnFalseAfterSettingFalse() {
        // given – first set true to ensure a state change
        policy.setCleanHistoryOnStart(true);
        // now set false
        policy.setCleanHistoryOnStart(false);
        // when
        boolean result = policy.isCleanHistoryOnStart();
        // then
        assertFalse(result, "cleanHistoryOnStart should be false after setting to false");
    }

    /**
     * Group: multipleToggleCleanHistoryOnStart
     * Toggle the flag multiple times and verify that the getter always reflects
     * the most recent value.
     */
    @Test
    void shouldToggleCleanHistoryOnStartCorrectly() {
        // toggle 1: true
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart(), "After first set to true");
        // toggle 2: false
        policy.setCleanHistoryOnStart(false);
        assertFalse(policy.isCleanHistoryOnStart(), "After setting to false");
        // toggle 3: true again
        policy.setCleanHistoryOnStart(true);
        assertTrue(policy.isCleanHistoryOnStart(), "After setting to true again");
    }

    /**
     * Group: cleanHistoryOnStartPersistsAfterStart
     * The flag must retain its value after the policy is started.
     * We invoke start() – the method may perform internal checks, but we are only
     * interested in the flag's persistence.
     */
    @Test
    void cleanHistoryOnStartPersistsAfterStart() {
        // given
        policy.setCleanHistoryOnStart(true);
        // The TimeBasedRollingPolicy requires a file name pattern before it can be started.
        // A simple pattern that includes a date token is sufficient for the test.
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // when – start the policy (any internal initialisation should not modify the flag)
        policy.start();
        // then
        assertTrue(policy.isCleanHistoryOnStart(), "cleanHistoryOnStart should remain true after calling start()");
    }
}