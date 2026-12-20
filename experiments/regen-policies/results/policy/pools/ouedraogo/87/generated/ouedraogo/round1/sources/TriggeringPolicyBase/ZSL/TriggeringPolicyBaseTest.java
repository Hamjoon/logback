package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 *
 * The class under test is abstract, therefore a minimal concrete implementation
 * is provided as an inner class solely for exercising the life‑cycle methods
 * {@code start()}, {@code stop()} and {@code isStarted()}.
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete subclass that satisfies the abstract contract.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<String> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, String event) {
            // The concrete logic is irrelevant for life‑cycle tests.
            return false;
        }
    }

    /**
     * Verify that a newly created instance reports not started.
     */
    @Test
    public void shouldBeNotStartedInitially() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        assertFalse("Policy should not be started before start() is called", policy.isStarted());
    }

    /**
     * Verify that invoking {@code start()} transitions the policy to the started state.
     */
    @Test
    public void startShouldMarkPolicyAsStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());
    }

    /**
     * Verify that invoking {@code stop()} transitions the policy to the stopped state.
     */
    @Test
    public void stopShouldMarkPolicyAsStopped() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start(); // bring it to a started state first
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }

    /**
     * Verify that repeated calls to {@code start()} keep the policy in the started state.
     */
    @Test
    public void multipleStartsShouldLeavePolicyStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        policy.start(); // second call should have no adverse effect
        assertTrue("Policy should remain started after multiple start() calls", policy.isStarted());
    }

    /**
     * Verify that repeated calls to {@code stop()} keep the policy in the stopped state.
     */
    @Test
    public void multipleStopsShouldLeavePolicyStopped() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        policy.stop();
        policy.stop(); // second call should have no adverse effect
        assertFalse("Policy should remain stopped after multiple stop() calls", policy.isStarted());
    }

    /**
     * Verify a start‑stop‑start sequence behaves as expected.
     */
    @Test
    public void startStopStartSequence() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // first start
        policy.start();
        assertTrue("Policy should be started after first start()", policy.isStarted());

        // stop
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());

        // start again
        policy.start();
        assertTrue("Policy should be started again after second start()", policy.isStarted());
    }

    /**
     * Verify that calling {@code stop()} on a never‑started policy leaves it not started.
     */
    @Test
    public void stopWithoutPriorStartLeavesNotStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.stop(); // should be safe even if never started
        assertFalse("Policy should remain not started after stop() without prior start()", policy.isStarted());
    }
}
