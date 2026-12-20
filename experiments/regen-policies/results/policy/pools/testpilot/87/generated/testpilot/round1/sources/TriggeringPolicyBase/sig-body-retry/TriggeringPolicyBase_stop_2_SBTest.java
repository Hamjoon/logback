package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Test that {@link TriggeringPolicyBase#stop()} correctly clears the started flag.
 */
public class TriggeringPolicyBase_stop_2_SBTest {

    /**
     * Simple concrete implementation of {@link TriggeringPolicyBase} so that we can
     * exercise the {@code stop()} method. The {@code isTriggeringEvent} method is
     * irrelevant for this test and therefore always returns {@code false}.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(File activeFile, Object event) {
            // The actual logic is not needed for this test.
            return false;
        }
    }

    @Test
    public void testStop() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        // Ensure the policy is started first so that we can verify the transition.
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Invoke the method under test.
        policy.stop();

        // Verify that the internal started flag has been cleared.
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
