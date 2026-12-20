package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_stop_2_STest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(Object event) {
                // No triggering logic needed for this test
                return false;
            }
        };

        // Initially the policy should not be started
        assertFalse("Policy should be stopped initially", policy.isStarted());

        // Start the policy and verify the state
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Stop the policy and verify that it is no longer started
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());

        // Stopping again must leave the state unchanged (still stopped)
        policy.stop();
        assertFalse("Policy should remain stopped after a second stop()", policy.isStarted());
    }
}
