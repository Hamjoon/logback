package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class TriggeringPolicyBase_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Create a concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<File> policy = new TriggeringPolicyBase<File>() {
            @Override
            public boolean isTriggeringEvent(File activeFile, File rolledFile) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // 1. Before start() the policy must report not started
        assertFalse("Policy should not be started before start()", policy.isStarted());

        // 2. After start() the policy must report started
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // 3. After stop() the policy must report not started again
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
