package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class TriggeringPolicyBase_stop_2_STest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File activeFile, Object event) {
                // Dummy implementation – not relevant for this test
                return false;
            }
        };

        // Ensure the policy is started before we stop it
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Invoke the method under test
        policy.stop();

        // Verify that the policy reports it is no longer started
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
