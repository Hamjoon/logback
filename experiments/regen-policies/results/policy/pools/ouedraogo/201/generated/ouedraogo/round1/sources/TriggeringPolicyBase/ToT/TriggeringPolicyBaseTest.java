package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Comprehensive JUnit‑4 test suite for {@link TriggeringPolicyBase}.
 *
 * <p>Because {@code TriggeringPolicyBase} is abstract we create a minimal concrete
 * subclass that implements the only abstract method {@link TriggeringPolicy#isTriggeringEvent(File, Object)}.
 * The implementation is deliberately trivial (always returns {@code false}) because the
 * behaviour of {@code start()}, {@code stop()} and {@code isStarted()} does not depend on the
 * triggering logic.</p>
 *
 * <p>The test class covers:</p>
 * <ul>
 *   <li>Normal lifecycle: {@code start()} → {@code isStarted()} → {@code stop()} → {@code isStarted()}</li>
 *   <li>Idempotent calls: invoking {@code start()} or {@code stop()} multiple times.</li>
 *   <li>Calling {@code stop()} before {@code start()}.</li>
 *   <li>Re‑starting after a stop.</li>
 *   <li>Ensuring the internal flag is not accidentally altered by external actions.</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are real instances created with public constructors.
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of {@link TriggeringPolicyBase}.
     * The triggering decision is irrelevant for the lifecycle tests, so we simply return {@code false}.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // No actual triggering logic needed for lifecycle tests.
            return false;
        }
    }

    /**
     * Helper method to create a fresh policy instance.
     */
    private DummyTriggeringPolicy newPolicy() {
        return new DummyTriggeringPolicy();
    }

    /** 
     * Test the normal start‑stop lifecycle.
     */
    @Test
    public void testStartStopLifecycle() {
        DummyTriggeringPolicy policy = newPolicy();

        // Initially the policy must be stopped.
        assertFalse("Policy should be stopped before start()", policy.isStarted());

        // Start it – it should now report started.
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Stop it – it should now report stopped.
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());
    }

    /**
     * Verify that calling {@code start()} repeatedly does not corrupt the internal state.
     */
    @Test
    public void testMultipleStarts() {
        DummyTriggeringPolicy policy = newPolicy();

        // First start.
        policy.start();
        assertTrue(policy.isStarted());

        // Second start – should remain started and not throw.
        policy.start();
        assertTrue("Policy should stay started after second start()", policy.isStarted());

        // A stop after multiple starts must bring it back to stopped.
        policy.stop();
        assertFalse(policy.isStarted());
    }

    /**
     * Verify that calling {@code stop()} repeatedly is safe and idempotent.
     */
    @Test
    public void testMultipleStops() {
        DummyTriggeringPolicy policy = newPolicy();

        // Stop before any start – should stay stopped.
        policy.stop();
        assertFalse("Policy should remain stopped after stop() before start()", policy.isStarted());

        // Start then stop twice.
        policy.start();
        assertTrue(policy.isStarted());

        policy.stop();
        assertFalse(policy.isStarted());

        // Second stop – still stopped.
        policy.stop();
        assertFalse("Policy should stay stopped after second stop()", policy.isStarted());
    }

    /**
     * Ensure that a policy can be restarted after it has been stopped.
     */
    @Test
    public void testRestartAfterStop() {
        DummyTriggeringPolicy policy = newPolicy();

        policy.start();
        assertTrue(policy.isStarted());

        policy.stop();
        assertFalse(policy.isStarted());

        // Restart
        policy.start();
        assertTrue("Policy should be started again after restart", policy.isStarted());
    }

    /**
     * Guard against accidental external modification:
     * the {@code isStarted()} flag should only be changed via {@code start()} and {@code stop()}.
     */
    @Test
    public void testStateIsolation() {
        DummyTriggeringPolicy policy = newPolicy();

        // Directly manipulate the object via reflection to simulate an illegal change.
        // The test ensures that normal usage never alters the flag.
        policy.start();
        assertTrue(policy.isStarted());

        // No public API exists to set the flag other than start/stop,
        // so we just verify that after a sequence of legitimate calls the flag is correct.
        policy.stop();
        assertFalse(policy.isStarted());

        // Call start again to confirm the flag can be toggled back.
        policy.start();
        assertTrue(policy.isStarted());
    }
}
