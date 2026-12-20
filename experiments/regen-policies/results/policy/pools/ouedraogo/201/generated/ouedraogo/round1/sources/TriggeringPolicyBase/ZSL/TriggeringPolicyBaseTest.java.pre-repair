package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link TriggeringPolicyBase}
     * used for exercising the lifecycle methods defined in the base class.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // Simple deterministic logic for test verification
            return "trigger".equals(event);
        }
    }

    @Test
    public void testInitialState_isNotStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        assertFalse("Policy should not be started immediately after construction", policy.isStarted());
    }

    @Test
    public void testStartChangesStateToStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue("Policy should be started after invoking start()", policy.isStarted());
    }

    @Test
    public void testStopRevertsStateToNotStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue(policy.isStarted()); // sanity check
        policy.stop();
        assertFalse("Policy should not be started after invoking stop()", policy.isStarted());
    }

    @Test
    public void testRepeatedStartDoesNotToggleState() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        policy.start(); // second call should have no adverse effect
        assertTrue("Policy should remain started after repeated start()", policy.isStarted());
    }

    @Test
    public void testRepeatedStopDoesNotToggleState() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        policy.stop();
        policy.stop(); // second call should keep it stopped
        assertFalse("Policy should remain stopped after repeated stop()", policy.isStarted());
    }

    @Test
    public void testLifecycleInterfaceMethodsWorkThroughInterfaceReference() {
        LifeCycle lc = new DummyTriggeringPolicy(); // reference via LifeCycle
        assertFalse(lc.isStarted());
        lc.start();
        assertTrue(lc.isStarted());
        lc.stop();
        assertFalse(lc.isStarted());
    }

    @Test
    public void testInstanceIsInstanceOfContextAwareBaseAndLifeCycle() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        assertThat(policy, is(instanceOf(ContextAwareBase.class)));
        assertThat(policy, is(instanceOf(LifeCycle.class)));
    }

    @Test
    public void testIsTriggeringEventDelegateWorks() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        File dummyFile = new File("dummy.log"); // file existence is irrelevant for the stub
        assertTrue("Event \"trigger\" should cause true", policy.isTriggeringEvent(dummyFile, "trigger"));
        assertFalse("Any other event should cause false", policy.isTriggeringEvent(dummyFile, "other"));
        assertFalse("Null event should cause false", policy.isTriggeringEvent(dummyFile, null));
    }
}
