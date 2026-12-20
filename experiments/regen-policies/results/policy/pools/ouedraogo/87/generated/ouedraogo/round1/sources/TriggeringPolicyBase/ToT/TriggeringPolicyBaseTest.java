package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 *
 * The class under test is a very small concrete implementation of
 * {@link ContextAwareBase} that adds simple lifecycle handling
 * (start/stop/isStarted).  The tests verify the contract of the
 * {@link LifeCycle} methods as defined by the interface hierarchy.
 *
 * A minimal concrete subclass is created inside the test suite because
 * {@code TriggeringPolicyBase} is abstract.  The subclass implements the
 * {@code isTriggeringEvent} method with a dummy implementation – the
 * method is not exercised in these tests because the lifecycle logic
 * does not depend on it.
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of {@link TriggeringPolicyBase}.
     *
     * @param <E> the type of the event (unused in these tests)
     */
    private static class DummyTriggeringPolicy<E> extends TriggeringPolicyBase<E> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, E event) {
            // Dummy implementation – not relevant for lifecycle tests.
            return false;
        }
    }

    /**
     * Verify that a newly created instance reports not started.
     */
    @Test
    public void testInitialStateNotStarted() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        assertFalse("Policy should not be started after construction", policy.isStarted());
    }

    /**
     * Verify that {@code start()} puts the policy into the started state.
     */
    @Test
    public void testStartSetsStarted() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        policy.start();
        assertTrue("Policy should be started after calling start()", policy.isStarted());
    }

    /**
     * Verify that {@code stop()} puts the policy into the stopped state.
     */
    @Test
    public void testStopSetsNotStarted() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        policy.start(); // first start to make the state true
        policy.stop();
        assertFalse("Policy should not be started after calling stop()", policy.isStarted());
    }

    /**
     * Verify a start‑stop‑start sequence yields the expected states.
     */
    @Test
    public void testStartStopSequence() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();

        // 1. start
        policy.start();
        assertTrue(policy.isStarted());

        // 2. stop
        policy.stop();
        assertFalse(policy.isStarted());

        // 3. start again
        policy.start();
        assertTrue(policy.isStarted());
    }

    /**
     * Verify that calling {@code start()} or {@code stop()} multiple times
     * does not change the expected boolean outcome and does not throw.
     */
    @Test
    public void testMultipleStartStopIdempotent() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();

        // Multiple starts
        policy.start();
        policy.start(); // second call should be a no‑op
        assertTrue("Policy should remain started after multiple start() calls", policy.isStarted());

        // Multiple stops
        policy.stop();
        policy.stop(); // second call should be a no‑op
        assertFalse("Policy should remain stopped after multiple stop() calls", policy.isStarted());

        // Start again twice
        policy.start();
        policy.start();
        assertTrue("Policy should be started after repeated start() calls", policy.isStarted());
    }

    /**
     * Verify that calling {@code stop()} before any {@code start()} leaves the
     * policy in the stopped state (i.e., {@code isStarted()} returns {@code false}).
     */
    @Test
    public void testStopBeforeStart() {
        DummyTriggeringPolicy<Object> policy = new DummyTriggeringPolicy<>();
        policy.stop(); // stop without prior start
        assertFalse("Policy should remain not started after stop() without prior start()", policy.isStarted());
    }
}
