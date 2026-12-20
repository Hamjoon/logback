package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(Object event) {
                // No real triggering logic needed for this test
                return false;
            }
        };

        // Initially the policy should not be started
        assertFalse("Policy should be not started before start()", policy.isStarted());

        // Start the policy and verify the flag changes to true
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Stop the policy and verify the flag returns to false
        policy.stop();
        assertFalse("Policy should be not started after stop()", policy.isStarted());
    }
}
