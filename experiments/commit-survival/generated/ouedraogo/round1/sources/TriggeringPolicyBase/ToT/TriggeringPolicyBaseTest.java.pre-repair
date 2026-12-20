package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 *
 * <p>The tests cover the life‑cycle methods {@code start()}, {@code stop()}
 * and {@code isStarted()}. A minimal concrete subclass is defined inside the
 * test file because {@code TriggeringPolicyBase} is abstract. The subclass
 * implements the single abstract method {@code isTriggeringEvent} with a
 * trivial implementation – the method body is irrelevant for the life‑cycle
 * tests.</p>
 *
 * <p>All test cases are written with JUnit 4 and use only the public API
 * that appears in the supplied source code and its declared dependencies.</p>
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of {@link TriggeringPolicyBase}
     * required for instantiation in tests.
     *
     * @param <E> the type of the event (unused in these tests)
     */
    private static class DummyTriggeringPolicy<E> extends TriggeringPolicyBase<E> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, E event) {
            // Trivial implementation – not used in lifecycle tests.
            return false;
        }
    }

    /**
     * Verify that a freshly created policy reports not started.
     */
    @Test
    public void newlyCreatedPolicyIsNotStarted() {
        TriggeringPolicyBase<Object> policy = new DummyTriggeringPolicy<>();
        assertFalse("Policy should be stopped before start() is called", policy.isStarted());
    }

    /**
     * The {@code start()} method must set the internal flag so that
     * {@code isStarted()} returns {@code true}.
     */
    @Test
    public void startSetsStartedFlag() {
        TriggeringPolicyBase<Object> policy = new DummyTriggeringPolicy<>();
        policy.start();
        assertTrue("Policy should be started after calling start()", policy.isStarted());
    }

    /**
     * Calling {@code start()} multiple times must leave the policy in the
     * started state (idempotent behaviour).
     */
    @Test
    public void startIsIdempotent() {
        TriggeringPolicyBase<Object> policy = new DummyTriggeringPolicy<>();
        policy.start();
        policy.start(); // second call – should have no adverse effect
        assertTrue("Policy should remain started after repeated start()", policy.isStarted());
    }

    /**
     * The {@code stop()} method must clear the started flag.
     */
    @Test
    public void stopClearsStartedFlag() {
        TriggeringPolicyBase<Object> policy = new DummyTriggeringPolicy<>();
        policy.start();
        policy.stop();
        assertFalse("Policy should be stopped after calling stop()", policy.isStarted());
    }

    /**
     * Stopping a policy that has never been started must leave it in the
     * stopped state without throwing an exception.
     */
    @Test
    public void stopWithoutPriorStartIsSafe() {
        TriggeringPolicyBase<Object> policy = new DummyTriggeringPolicy<>();
        // No start() call here
        policy.stop(); // should be a no‑op
        assertFalse("Policy should remain stopped when stop() is called before start()", policy.isStarted());
    }

    /**
     * After a stop, a subsequent start must bring the policy back to the
     * started state.
     */
    @Test
    public void startAfterStopReturnsToStartedState() {
        TriggeringPolicyBase<Object> policy = new DummyTriggeringPolicy<>();
        policy.start();
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());

        policy.start();
        assertTrue("Policy should be started after start() following a stop()", policy.isStarted());
    }

    /**
     * Repeated stop calls must be harmless (idempotent).
     */
    @Test
    public void stopIsIdempotent() {
        TriggeringPolicyBase<Object> policy = new DummyTriggeringPolicy<>();
        policy.start();
        policy.stop();
        policy.stop(); // second call – should not change state
        assertFalse("Policy should stay stopped after repeated stop()", policy.isStarted());
    }
}
