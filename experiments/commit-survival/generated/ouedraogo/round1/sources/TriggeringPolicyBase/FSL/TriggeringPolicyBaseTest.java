package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 *
 * The class under test is abstract, therefore a minimal concrete implementation
 * is provided inside the test suite. The tests focus on the lifecycle management
 * methods inherited from {@link ch.qos.logback.core.spi.LifeCycle} and the
 * internal {@code start} flag handling.
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete subclass of {@link TriggeringPolicyBase} that
     * implements the abstract {@code isTriggeringEvent} method.
     *
     * @param <E> the type of the event (unused in this test)
     */
    private static class DummyTriggeringPolicy<E> extends TriggeringPolicyBase<E> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, E event) {
            // For the purpose of these tests the implementation is irrelevant.
            return false;
        }
    }

    @Test
    public void testInitialStateIsNotStarted() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        assertFalse("Policy should not be started before start() is called", policy.isStarted());
    }

    @Test
    public void testStartSetsStartedFlag() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        policy.start();
        assertTrue("Policy should be started after start() is called", policy.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        policy.start();
        assertTrue("Pre‑condition: policy must be started", policy.isStarted());

        policy.stop();
        assertFalse("Policy should not be started after stop() is called", policy.isStarted());
    }

    @Test
    public void testMultipleStartCallsDoNotToggleState() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        policy.start();
        assertTrue(policy.isStarted());

        // Call start again – the state should remain true.
        policy.start();
        assertTrue("Repeated start() calls must keep the policy started", policy.isStarted());
    }

    @Test
    public void testStopWithoutStartLeavesPolicyStopped() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        // Directly invoking stop() without a prior start()
        policy.stop();
        assertFalse("Policy should remain not started after stop() without prior start()", policy.isStarted());
    }

    @Test
    public void testStartStopStartCycle() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();

        // First start
        policy.start();
        assertTrue("Policy should be started after first start()", policy.isStarted());

        // Stop
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());

        // Start again
        policy.start();
        assertTrue("Policy should be started again after second start()", policy.isStarted());
    }

    @Test
    public void testIsTriggeringEventReturnsImplementedValue() {
        DummyTriggeringPolicy<String> policy = new DummyTriggeringPolicy<>();
        // The dummy implementation always returns false.
        boolean result = policy.isTriggeringEvent(null, "anyEvent");
        assertFalse("Dummy implementation of isTriggeringEvent should return false", result);
    }
}
