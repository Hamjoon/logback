package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class TriggeringPolicyBase_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a minimal concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // No triggering logic needed for this test
                return false;
            }
        };

        // Verify the policy is not started initially
        assertFalse("Policy should not be started before start()", policy.isStarted());

        // Call the method under test
        policy.start();

        // Verify that the policy reports it has been started
        assertTrue("Policy should be started after start()", policy.isStarted());
    }
}
