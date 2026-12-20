package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.CompressionMode;

class RollingPolicyBase_stop_Test {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} used only for
     * exercising the {@code stop()} behaviour.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // RollingPolicyBase already provides implementations for most methods.
        // We only need to supply the abstract methods required by the
        // {@link RollingPolicy} interface.
        @Override
        public void setFileNamePattern(String fnp) {
            // No‑op for the test – the pattern is irrelevant for stop().
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // No‑op – parent handling is not needed for this test.
        }

        @Override
        public String getFileNamePattern() {
            // Not used in the test.
            return null;
        }

        @Override
        public String getActiveFileName() {
            // Not used in the test – return a dummy value.
            return null;
        }

        @Override
        public void rollover() throws RolloverFailure {
            // No‑op for the test – we never trigger a rollover.
        }
    }

    @Test
    void stopShouldClearStartedFlagWhenPolicyWasStarted() {
        // GIVEN: a policy that has been started
        TestRollingPolicy policy = new TestRollingPolicy();
        // uses RollingPolicyBase.start()
        policy.start();
        assertTrue(policy.isStarted(), "Precondition: policy must be started before stop()");
        // WHEN: stop() is invoked
        policy.stop();
        // THEN: the started flag is cleared
        assertFalse(policy.isStarted(), "Policy should report not started after stop()");
    }

    @Test
    void stopShouldLeaveStartedFlagFalseWhenPolicyWasNotStarted() {
        // GIVEN: a brand‑new policy that has never been started
        TestRollingPolicy policy = new TestRollingPolicy();
        assertFalse(policy.isStarted(), "Precondition: policy must be not started before stop()");
        // WHEN: stop() is invoked
        policy.stop();
        // THEN: the started flag remains false (no side‑effects)
        assertFalse(policy.isStarted(), "Policy should still report not started after stop()");
    }

    @Test
    void stopIsIdempotentWhenCalledTwiceConsecutively() {
        // GIVEN: a started policy
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.start();
        assertTrue(policy.isStarted(), "Precondition: policy must be started before first stop()");
        // WHEN: stop() is called twice in a row
        policy.stop();
        // second invocation should be a no‑op
        policy.stop();
        // THEN: the started flag stays false and no exception is thrown
        assertFalse(policy.isStarted(), "Policy should remain not started after two stop() calls");
    }

    @Test
    void stopDoesNotAlterCompressionMode() {
        // GIVEN: a policy with its default compression mode
        TestRollingPolicy policy = new TestRollingPolicy();
        CompressionMode before = policy.getCompressionMode();
        // WHEN: stop() is invoked
        policy.stop();
        // THEN: the compression mode is unchanged
        CompressionMode after = policy.getCompressionMode();
        assertEquals(before, after, "CompressionMode must be unchanged by stop(); expected " + before + " but got " + after);
    }

    @Test
    void stopRemainsSafeAcrossMixedStartStopCycles() {
        // GIVEN: a fresh policy
        TestRollingPolicy policy = new TestRollingPolicy();
        // WHEN: execute the sequence start(), stop(), stop(), start(), stop()
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after first start()");
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should be not started after first stop()");
        // idempotent second stop
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should still be not started after second stop()");
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started again after second start()");
        policy.stop();
        // THEN: final state must be not started
        assertFalse(policy.isStarted(), "After the full start/stop cycle the policy must report not started");
    }
}
