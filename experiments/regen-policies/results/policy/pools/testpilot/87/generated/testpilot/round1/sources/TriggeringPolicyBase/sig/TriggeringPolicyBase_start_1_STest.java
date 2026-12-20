package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_start_1_STest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(Object event) {
                // Simple stub implementation – not relevant for start()
                return false;
            }
        };

        // Before start() the policy must not be marked as started
        assertFalse("Policy should not be started before start() is called", policy.isStarted());

        // Invoke start()
        policy.start();

        // After start() the policy must be marked as started
        assertTrue("Policy should be started after start() is called", policy.isStarted());

        // Re‑invoking start() must leave the policy in the started state (idempotent)
        policy.start();
        assertTrue("Policy should remain started after a second start() call", policy.isStarted());
    }
}
