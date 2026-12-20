package ch.qos.logback.core.rolling;
import ch.qos.logback.core.spi.LifeCycle;


import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 * <p>
 * The abstract class only provides lifecycle handling (start/stop/isStarted).
 * These tests verify that the lifecycle contract defined by {@link LifeCycle}
 * is correctly implemented, including edge‑cases such as repeated calls and
 * usage through the {@link TriggeringPolicy} and {@link LifeCycle} interfaces.
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of {@link TriggeringPolicyBase}
     * required for instantiation. The {@code isTriggeringEvent} method
     * is irrelevant for the lifecycle tests and simply returns {@code false}.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // No real triggering logic needed for lifecycle tests.
            return false;
        }
    }

    @Test
    public void testInitialStateIsNotStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        assertFalse("Policy must be not started before start() is called", policy.isStarted());
    }

    @Test
    public void testStartSetsStartedTrue() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());
    }

    @Test
    public void testStopSetsStartedFalse() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start(); // ensure we are in started state first
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());
    }

    @Test
    public void testRepeatedStartHasNoSideEffect() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue(policy.isStarted());

        // second start – should keep the state true and not throw
        policy.start();
        assertTrue("Repeated start() should keep the policy started", policy.isStarted());
    }

    @Test
    public void testRepeatedStopHasNoSideEffect() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        // stop without a prior start – should simply leave the flag false
        policy.stop();
        assertFalse(policy.isStarted());

        // start then stop twice
        policy.start();
        assertTrue(policy.isStarted());

        policy.stop();
        assertFalse(policy.isStarted());

        // second stop – still false and no exception
        policy.stop();
        assertFalse("Repeated stop() should keep the policy stopped", policy.isStarted());
    }

    @Test
    public void testLifecycleThroughInterfaceReference() {
        // The object implements both TriggeringPolicy and LifeCycle.
        LifeCycle lifecycle = new DummyTriggeringPolicy();

        // initially not started
        assertFalse(lifecycle.isStarted());

        // start via LifeCycle reference
        lifecycle.start();
        assertTrue(lifecycle.isStarted());

        // stop via LifeCycle reference
        lifecycle.stop();
        assertFalse(lifecycle.isStarted());
    }

    @Test
    public void testPolicyMethodsDoNotInteractWithLengthCounter() {
        // TriggeringPolicy provides a default getLengthCounter() method.
        // The base class does not expose it, but we can call it through the interface.
        TriggeringPolicy<Object> policy = new DummyTriggeringPolicy();

        // The default implementation should return null (as defined in the interface default method).
        assertNull("Default getLengthCounter() should return null", policy.getLengthCounter());
    }

    @Test
    public void testIsTriggeringEventCanBeCalledEvenWhenNotStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // The method should be callable regardless of lifecycle state.
        // We pass null arguments because the dummy implementation ignores them.
        assertFalse("Dummy implementation always returns false", policy.isTriggeringEvent(null, null));

        // After start, behaviour is unchanged.
        policy.start();
        assertFalse(policy.isTriggeringEvent(null, null));
    }
}
