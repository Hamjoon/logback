package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 *
 * The abstract class itself does not contain any complex logic – it only
 * manages the {@code started} flag defined by the {@link LifeCycle} interface.
 * To test it we provide a minimal concrete implementation that returns a
 * deterministic value for {@link TriggeringPolicy#isTriggeringEvent(java.io.File, Object)}.
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete subclass of {@link TriggeringPolicyBase}.
     * The {@code isTriggeringEvent} method simply returns {@code false}
     * because the behaviour of this method is irrelevant for the tests
     * that focus on the life‑cycle management provided by {@code TriggeringPolicyBase}.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, Object event) {
            // No real triggering logic needed for these tests.
            return false;
        }
    }

    @Test
    public void testInitialState_isNotStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        assertFalse("Policy should not be started after construction", policy.isStarted());
    }

    @Test
    public void testStart_setsStartedFlag() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue("Policy should be started after calling start()", policy.isStarted());
    }

    @Test
    public void testStop_resetsStartedFlag() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start(); // first start it
        policy.stop();
        assertFalse("Policy should not be started after calling stop()", policy.isStarted());
    }

    @Test
    public void testStartStopSequence_multipleTransitions() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // 1st start
        policy.start();
        assertTrue(policy.isStarted());

        // 1st stop
        policy.stop();
        assertFalse(policy.isStarted());

        // 2nd start
        policy.start();
        assertTrue(policy.isStarted());

        // 2nd stop
        policy.stop();
        assertFalse(policy.isStarted());
    }

    @Test
    public void testMultipleStarts_idempotent() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        policy.start();
        assertTrue(policy.isStarted());

        // calling start again should leave the flag true and not throw
        policy.start();
        assertTrue(policy.isStarted());
    }

    @Test
    public void testMultipleStops_idempotent() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // Ensure we are in stopped state first
        assertFalse(policy.isStarted());

        // calling stop repeatedly should keep the flag false and not throw
        policy.stop();
        assertFalse(policy.isStarted());

        policy.stop();
        assertFalse(policy.isStarted());
    }

    @Test
    public void testStartThenStopThenStart_again() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        policy.start();
        assertTrue(policy.isStarted());

        policy.stop();
        assertFalse(policy.isStarted());

        policy.start();
        assertTrue(policy.isStarted());
    }
}
