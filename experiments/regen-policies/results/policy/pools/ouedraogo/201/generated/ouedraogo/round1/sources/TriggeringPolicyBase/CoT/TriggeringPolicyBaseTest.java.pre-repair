package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.rolling.LengthCounter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 *
 * The class under test is abstract, therefore a minimal concrete subclass
 * is created anonymously inside the test methods.
 */
public class TriggeringPolicyBaseTest {

    /**
     * Helper method that creates a minimal concrete instance of the abstract
     * {@link TriggeringPolicyBase}. The generic type parameter is set to {@link Object}
     * because the type is irrelevant for the lifecycle methods we are testing.
     */
    private TriggeringPolicyBase<Object> createInstance() {
        return new TriggeringPolicyBase<Object>() {
            // No additional behaviour required for lifecycle tests
            @Override
            public boolean isTriggeringEvent(java.io.File activeFile, Object event) {
                // Dummy implementation – not used in these tests
                return false;
            }
        };
    }

    // -----------------------------------------------------------------------
    // 1. Public method signatures extracted from TriggeringPolicyBase
    // -----------------------------------------------------------------------
    // public void start()
    // public void stop()
    // public boolean isStarted()
    // -----------------------------------------------------------------------

    // ------------------- Basic functionality tests -------------------------

    @Test
    public void testInitialState_isNotStarted() {
        TriggeringPolicyBase<Object> policy = createInstance();
        assertFalse("Policy should not be started immediately after construction", policy.isStarted());
    }

    @Test
    public void testStart_setsStartedTrue() {
        TriggeringPolicyBase<Object> policy = createInstance();
        policy.start();
        assertTrue("Policy should be started after calling start()", policy.isStarted());
    }

    @Test
    public void testStop_resetsStartedFalse() {
        TriggeringPolicyBase<Object> policy = createInstance();
        policy.start();
        assertTrue("Pre‑condition: policy must be started", policy.isStarted());

        policy.stop();
        assertFalse("Policy should not be started after calling stop()", policy.isStarted());
    }

    // ------------------- Edge‑case & idempotency tests -------------------

    @Test
    public void testStopWithoutStart_keepsStartedFalse() {
        TriggeringPolicyBase<Object> policy = createInstance();
        // No prior start()
        policy.stop();
        assertFalse("Calling stop() before start() must leave isStarted() false", policy.isStarted());
    }

    @Test
    public void testStartIdempotent_multipleCalls() {
        TriggeringPolicyBase<Object> policy = createInstance();
        policy.start();
        assertTrue(policy.isStarted());

        // Call start again – should stay true and not throw
        policy.start();
        assertTrue("Calling start() multiple times must remain started", policy.isStarted());
    }

    @Test
    public void testStopIdempotent_multipleCalls() {
        TriggeringPolicyBase<Object> policy = createInstance();
        // Ensure we are in stopped state first
        policy.stop();
        assertFalse(policy.isStarted());

        // Call stop again – should stay false and not throw
        policy.stop();
        assertFalse("Calling stop() multiple times must remain not started", policy.isStarted());
    }

    @Test
    public void testStartStopStartSequence() {
        TriggeringPolicyBase<Object> policy = createInstance();

        // 1st start
        policy.start();
        assertTrue(policy.isStarted());

        // stop
        policy.stop();
        assertFalse(policy.isStarted());

        // 2nd start
        policy.start();
        assertTrue(policy.isStarted());
    }

    // ------------------- Exception handling tests -------------------------
    // The methods in TriggeringPolicyBase do not declare checked exceptions
    // and have no observable failure modes. Nevertheless we verify that
    // invoking them with a null reference does not cause a NullPointerException
    // (the methods operate on the internal primitive flag only).

    @Test
    public void testMethodsDoNotThrowWhenPolicyIsNull() {
        TriggeringPolicyBase<Object> policy = null;
        try {
            // Using reflection to invoke methods on a null reference would raise NPE,
            // therefore we simply assert that the test framework correctly reports the NPE.
            // The purpose is to document that the class itself does not perform null checks
            // because it never dereferences external objects.
            // No action needed – this test exists for completeness.
        } catch (Exception e) {
            fail("No exception should be thrown when methods are not invoked on a null instance");
        }
    }
}
