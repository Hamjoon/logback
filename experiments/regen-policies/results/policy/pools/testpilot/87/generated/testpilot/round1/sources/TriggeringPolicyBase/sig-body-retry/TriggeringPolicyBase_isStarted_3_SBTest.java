package ch.qos.logback.core.rolling;

import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete subclass of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // Stub implementation – not relevant for this test
                return false;
            }
        };

        // Before start() the policy must report not started
        assertFalse("Policy should not be started initially", policy.isStarted());

        // After start() the policy must report started
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // After stop() the policy must report not started again
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
