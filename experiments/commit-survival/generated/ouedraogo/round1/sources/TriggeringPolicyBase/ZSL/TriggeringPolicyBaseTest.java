package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link TriggeringPolicyBase}
     * so that we can instantiate it and exercise the lifecycle methods.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<String> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, String event) {
            // For testing purposes we simply return true if the event string equals
            // the file name, otherwise false.
            if (activeFile == null || event == null) {
                return false;
            }
            return activeFile.getName().equals(event);
        }
    }

    @Test
    public void testInitialStateIsNotStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        // By contract a newly constructed policy must report not started.
        assertFalse("Policy should not be started after construction", policy.isStarted());
    }

    @Test
    public void testStartChangesStateToStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());
    }

    @Test
    public void testStopChangesStateToNotStarted() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue(policy.isStarted()); // sanity check
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }

    @Test
    public void testStartIsIdempotent() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue(policy.isStarted());
        // Call start again – state must remain started and no exception should be thrown.
        policy.start();
        assertTrue("Calling start() multiple times must keep the policy started", policy.isStarted());
    }

    @Test
    public void testStopWhenNotStartedIsSafe() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        // Policy is not started yet.
        policy.stop(); // should simply set the flag to false without error.
        assertFalse("Policy should remain not started after stop() when it was never started", policy.isStarted());
    }

    @Test
    public void testImplementsLifeCycleAndTriggeringPolicyInterfaces() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        assertThat("Policy should be an instance of LifeCycle", policy, instanceOf(LifeCycle.class));
        assertThat("Policy should be an instance of TriggeringPolicy", policy, instanceOf(TriggeringPolicy.class));
    }

    @Test
    public void testIsTriggeringEventLogic() throws Exception {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        java.io.File file = java.io.File.createTempFile("triggerTest", ".log");
        try {
            // The dummy implementation returns true only when the file name matches the event string.
            String matchingEvent = file.getName();
            String nonMatchingEvent = "someOtherName";

            assertTrue("Event matching file name should trigger", policy.isTriggeringEvent(file, matchingEvent));
            assertFalse("Event not matching file name should not trigger", policy.isTriggeringEvent(file, nonMatchingEvent));
            assertFalse("Null event should not trigger", policy.isTriggeringEvent(file, null));
            assertFalse("Null file should not trigger", policy.isTriggeringEvent(null, matchingEvent));
        } finally {
            // Clean up the temporary file.
            file.delete();
        }
    }

    @Test
    public void testContextAwareBaseFunctionality() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // ContextAwareBase allows a null context; we verify that the getter returns what we set.
        policy.setContext(null);
        assertNull("Context should be null after setting null", policy.getContext());

        // We can also set a dummy Context implementation. Since the Context interface is not
        // part of the provided API, we use an anonymous class with no behaviour.
        Context dummyContext = new Context() {
            // No methods are defined in the supplied API; this is a placeholder.
        };
        policy.setContext(dummyContext);
        assertSame("Getter should return the exact Context instance that was set", dummyContext, policy.getContext());
    }
}
