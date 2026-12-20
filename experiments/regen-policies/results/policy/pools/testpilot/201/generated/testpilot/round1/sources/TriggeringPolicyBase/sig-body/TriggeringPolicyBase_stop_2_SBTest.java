package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // Ensure the policy is started first
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Invoke the method under test
        policy.stop();

        // Verify that the internal started flag has been cleared
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
