package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a minimal concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(Object event) {
                // No real triggering logic needed for this test
                return false;
            }
        };

        // Before start() the policy must not be marked as started
        assertFalse("Policy should be stopped before start()", policy.isStarted());

        // Invoke the method under test
        policy.start();

        // After start() the policy must report that it is started
        assertTrue("Policy should be started after invoking start()", policy.isStarted());
    }
}
