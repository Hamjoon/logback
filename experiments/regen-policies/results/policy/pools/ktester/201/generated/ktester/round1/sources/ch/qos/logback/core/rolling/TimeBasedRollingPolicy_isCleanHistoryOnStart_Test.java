package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.FileAppender;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_isCleanHistoryOnStart_Test {

    /**
     * Instance under test.
     */
    private TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        policy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the policy if it was started in a test.
        if (policy != null) {
            policy.stop();
        }
        policy = null;
    }

    @Test
    void defaultCleanHistoryOnStart_isFalse() {
        // GIVEN a freshly constructed TimeBasedRollingPolicy
        // WHEN we query the clean‑history flag
        boolean result = policy.isCleanHistoryOnStart();
        // THEN it should be false (the default value)
        assertFalse(result, "cleanHistoryOnStart should be false by default");
    }

    @Test
    void setCleanHistoryOnStart_changesFlag() {
        // GIVEN a freshly constructed TimeBasedRollingPolicy
        // WHEN we enable clean‑history on start
        policy.setCleanHistoryOnStart(true);
        // THEN the getter should reflect the new value
        assertTrue(policy.isCleanHistoryOnStart(), "cleanHistoryOnStart should be true after calling setCleanHistoryOnStart(true)");
        // WHEN we disable it again
        policy.setCleanHistoryOnStart(false);
        // THEN the getter should return false
        assertFalse(policy.isCleanHistoryOnStart(), "cleanHistoryOnStart should be false after calling setCleanHistoryOnStart(false)");
    }

    /**
     * Verifies that the {@code cleanHistoryOnStart} flag retains its value after the
     * policy has been started. The {@code start()} method requires a minimal
     * configuration (a file name pattern and a context), which we provide before
     * invoking it.
     *
     * @param flag the value to set before calling {@code start()}
     */
    @ParameterizedTest(name = "cleanHistoryOnStart={0} is preserved after start()")
    @ValueSource(booleans = { true, false })
    void cleanHistoryPreservedAfterStart(boolean flag) {
        // GIVEN a policy with the flag set to the supplied value
        policy.setCleanHistoryOnStart(flag);
        // Minimal configuration required for start():
        //   - a file name pattern (any syntactically valid pattern)
        //   - a logging context (required by RollingPolicyBase)
        //   - a parent FileAppender (required by the naming/triggering policy)
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        policy.setContext(new ContextBase());
        // Create a very simple FileAppender to act as the parent.
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(policy.getContext());
        // dummy file, never actually written in the test
        appender.setFile("dummy.log");
        appender.start();
        // Attach the parent to the rolling policy.
        policy.setParent(appender);
        // WHEN the policy is started
        policy.start();
        // THEN the flag must still hold the original value
        assertEquals(flag, policy.isCleanHistoryOnStart(), "cleanHistoryOnStart flag should be preserved after start()");
    }
}
