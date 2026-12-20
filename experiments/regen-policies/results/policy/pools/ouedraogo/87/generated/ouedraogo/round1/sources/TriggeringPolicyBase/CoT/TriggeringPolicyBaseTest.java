package ch.qos.logback.core.rolling;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 *
 * The class under test is abstract, therefore a minimal concrete
 * implementation is provided inside the test suite.
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete subclass of {@link TriggeringPolicyBase} used only for
     * exercising the lifecycle methods defined in the base class.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<String> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, String event) {
            // Dummy implementation – not relevant for lifecycle testing
            return false;
        }
    }

    /**
     * Extracted public methods of {@link TriggeringPolicyBase}:
     *
     * <ul>
     *   <li>void start()</li>
     *   <li>void stop()</li>
     *   <li>boolean isStarted()</li>
     * </ul>
     */

    /**
     * Verify that a freshly created policy is not started.
     */
    @Test
    public void testInitialState_notStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        assertFalse("Policy should be not started initially", policy.isStarted());
    }

    /**
     * Verify that invoking {@code start()} puts the policy into the started state.
     */
    @Test
    public void testStart_setsStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());
    }

    /**
     * Verify that invoking {@code stop()} puts the policy into the stopped state.
     */
    @Test
    public void testStop_setsNotStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start(); // first start it
        policy.stop();
        assertFalse("Policy should be not started after stop()", policy.isStarted());
    }

    /**
     * Verify a start‑stop‑start sequence works as expected.
     */
    @Test
    public void testStartStopStart_sequence() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // first start
        policy.start();
        assertTrue(policy.isStarted());

        // stop
        policy.stop();
        assertFalse(policy.isStarted());

        // start again
        policy.start();
        assertTrue(policy.isStarted());
    }

    /**
     * Verify that calling {@code start()} multiple times does not toggle the state
     * or raise an exception (idempotent start).
     */
    @Test
    public void testMultipleStarts_idempotent() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        policy.start();
        assertTrue(policy.isStarted());

        // second start – should remain started
        policy.start();
        assertTrue("Policy should stay started after a second start()", policy.isStarted());
    }

    /**
     * Verify that calling {@code stop()} multiple times is also idempotent.
     */
    @Test
    public void testMultipleStops_idempotent() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // stop without a prior start – should stay not started
        policy.stop();
        assertFalse(policy.isStarted());

        // start then stop twice
        policy.start();
        assertTrue(policy.isStarted());

        policy.stop();
        assertFalse(policy.isStarted());

        policy.stop(); // second stop – still not started
        assertFalse("Policy should stay not started after a second stop()", policy.isStarted());
    }

    /**
     * Verify that calling {@code stop()} before any {@code start()} does not
     * cause unexpected side effects (no exception, state remains false).
     */
    @Test
    public void testStopBeforeStart_noException() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // Directly stop
        policy.stop();

        // The state must be false and no exception should have been thrown
        assertFalse(policy.isStarted());
    }

    /**
     * Verify that the lifecycle methods are inherited from {@link LifeCycle}
     * and behave consistently with the contract.
     */
    @Test
    public void testLifeCycleContract() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // Initially not started
        assertFalse(policy.isStarted());

        // Start
        ((LifeCycle) policy).start();
        assertTrue(policy.isStarted());

        // Stop via LifeCycle reference
        ((LifeCycle) policy).stop();
        assertFalse(policy.isStarted());
    }
}
