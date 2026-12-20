package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.CompressionMode;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_stop_Test {

    @Mock
    Context // provided by MockitoExtension
    mockContext;

    @Mock
    FileAppender<?> // dummy appender required for start()
    mockAppender;

    private TestRollingPolicy policy;

    /**
     * Minimal concrete subclass used only for testing the base behaviour.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        protected void adjustCompressionModeAndFileNamePatternStrIfNecessary() {
            // No‑op for the test
        }

        @Override
        protected void determineCompressionMode() {
            // No‑op for the test
        }

        // RollingPolicyBase (through RollingPolicy) requires this method.
        @Override
        public String getActiveFileName() {
            // Not needed for the stop‑related tests; return null.
            return null;
        }

        // RollingPolicy also declares rollover(); provide a no‑op implementation.
        @Override
        public void rollover() {
            // No‑op – the tests do not exercise rolling.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete policy and wire the required collaborators.
        policy = new TestRollingPolicy();
        policy.setContext(mockContext);
        policy.setParent(mockAppender);
        // Provide a file‑name pattern so that start() can succeed.
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // The start() implementation of RollingPolicyBase (or a subclass) will
        // set the internal 'started' flag to true.
        policy.start();
        // Guard against a faulty start implementation – the tests assume it works.
        assertTrue(policy.isStarted(), "Policy should be started after setup");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side effects.
        if (policy != null && policy.isStarted()) {
            policy.stop();
        }
        policy = null;
    }

    @Test
    void stopShouldSetStartedFalseWhenPolicyIsRunning() {
        // Pre‑condition verified in @BeforeEach
        assertTrue(policy.isStarted(), "Pre‑condition: policy must be started");
        // Exercise the method under test
        policy.stop();
        // Verify that the internal started flag is cleared
        assertFalse(policy.isStarted(), "Policy should report not started after stop()");
    }

    @Test
    void stopWhenAlreadyStoppedShouldLeaveStartedFalse() {
        // Bring the policy to a stopped state first
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should be stopped before invoking stop again");
        // Invoke stop again – it should be a no‑op but must not throw
        policy.stop();
        // The state must remain not started
        assertFalse(policy.isStarted(), "Policy should remain not started after second stop()");
    }

    @Test
    @DisplayName("stop() on a freshly created (never started) policy leaves started flag false")
    void stopOnNeverStartedPolicyShouldLeaveStartedFalse() {
        // Create a new instance without calling start()
        TestRollingPolicy freshPolicy = new TestRollingPolicy();
        freshPolicy.setContext(mockContext);
        freshPolicy.setParent(mockAppender);
        // No call to start(); the policy is never started.
        // Verify pre‑condition
        assertFalse(freshPolicy.isStarted(), "Policy should not be started initially");
        // Call stop()
        freshPolicy.stop();
        // The started flag must still be false
        assertFalse(freshPolicy.isStarted(), "Policy should remain not started after stop()");
    }

    @Test
    @DisplayName("stop() does not alter compressionMode or fileNamePatternStr")
    void stopDoesNotChangeOtherState() {
        // Create a fresh policy without setting any file‑name pattern.
        TestRollingPolicy freshPolicy = new TestRollingPolicy();
        freshPolicy.setContext(mockContext);
        freshPolicy.setParent(mockAppender);
        // No call to setFileNamePattern() – fileNamePatternStr stays null.
        // No call to start() – we only care about the fields that stop() must not modify.
        // Capture the initial state
        // expected NONE
        CompressionMode initialCompressionMode = freshPolicy.getCompressionMode();
        // expected null
        String initialFileNamePattern = freshPolicy.getFileNamePattern();
        // Ensure the initial state matches the expectation
        assertEquals(CompressionMode.NONE, initialCompressionMode, "Initial compression mode should be NONE");
        assertNull(initialFileNamePattern, "Initial fileNamePatternStr should be null before any configuration");
        // Invoke stop()
        freshPolicy.stop();
        // Verify that stop() left the unrelated fields untouched
        assertEquals(CompressionMode.NONE, freshPolicy.getCompressionMode(), "Compression mode must remain NONE after stop()");
        assertNull(freshPolicy.getFileNamePattern(), "fileNamePatternStr must remain null after stop()");
    }
}
