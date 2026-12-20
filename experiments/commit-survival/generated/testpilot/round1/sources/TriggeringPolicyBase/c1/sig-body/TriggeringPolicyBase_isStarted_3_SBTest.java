package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract TriggeringPolicyBase using an anonymous class
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(Object event) {
                // Simple implementation – never triggers
                return false;
            }
        };

        // Initially the policy must not be started
        assertFalse("Policy should not be started before start() is called", policy.isStarted());

        // Start the policy and verify the flag changes to true
        policy.start();
        assertTrue("Policy should be started after start() is called", policy.isStarted());

        // Stop the policy and verify the flag returns to false
        policy.stop();
        assertFalse("Policy should not be started after stop() is called", policy.isStarted());
    }
}
