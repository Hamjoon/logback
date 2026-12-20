package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 *
 * The class under test is abstract, therefore a minimal concrete
 * implementation is provided inside the test file (DummyTriggeringPolicy)
 * solely to allow instantiation.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal lifecycle behavior (start/stop/isStarted)</li>
 *   <li>Edge‑case scenarios such as repeated start/stop calls</li>
 * </ul>
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete subclass needed to instantiate the abstract
     * {@link TriggeringPolicyBase}.  The {@code isTriggeringEvent}
     * method is irrelevant for the lifecycle tests, so it simply returns
     * {@code false}.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            return false;
        }
    }

    // -----------------------------------------------------------------
    // 1. Verify the public API (method signatures) exists.
    // -----------------------------------------------------------------
    @Test
    public void publicMethodsExistence() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // The following calls compile only if the signatures are correct.
        policy.start();                           // void start()
        policy.stop();                            // void stop()
        boolean started = policy.isStarted();    // boolean isStarted()
        assertFalse(started); // initial state must be false
    }

    // -----------------------------------------------------------------
    // 2. Basic lifecycle tests.
    // -----------------------------------------------------------------
    @Test
    public void initiallyNotStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        assertFalse("Policy should be not started after construction", policy.isStarted());
    }

    @Test
    public void startSetsStartedTrue() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());
    }

    @Test
    public void stopSetsStartedFalse() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start(); // first start
        policy.stop();  // then stop
        assertFalse("Policy should be not started after stop()", policy.isStarted());
    }

    @Test
    public void startThenStopThenStartAgain() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue(policy.isStarted());

        policy.stop();
        assertFalse(policy.isStarted());

        policy.start();
        assertTrue(policy.isStarted());
    }

    // -----------------------------------------------------------------
    // 3. Edge‑case tests – repeated calls.
    // -----------------------------------------------------------------
    @Test
    public void repeatedStartCallsAreIdempotent() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // Call start several times
        policy.start();
        policy.start();
        policy.start();

        assertTrue("Policy should remain started after repeated start()", policy.isStarted());
    }

    @Test
    public void repeatedStopCallsAreIdempotent() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // Ensure we are in stopped state first
        assertFalse(policy.isStarted());

        // Call stop several times
        policy.stop();
        policy.stop();

        assertFalse("Policy should remain stopped after repeated stop()", policy.isStarted());
    }

    @Test
    public void stopWithoutPriorStartDoesNotThrow() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // Directly stop without a preceding start – should be safe
        policy.stop();

        // State must still be false
        assertFalse(policy.isStarted());
    }

    // -----------------------------------------------------------------
    // 4. Verify that the class still works when the Context is null.
    //    (ContextAwareBase provides a setContext/getContext pair; we do not
    //    set a context here, merely ensure no NPE is thrown by lifecycle methods.)
    // -----------------------------------------------------------------
    @Test
    public void lifecycleMethodsDoNotRequireContext() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // No context is set; invoke lifecycle methods
        policy.start();
        assertTrue(policy.isStarted());

        policy.stop();
        assertFalse(policy.isStarted());
    }
}
