package ch.qos.logback.core.rolling;

import org.junit.Test;
import java.io.File;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete subclass of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // No real triggering logic needed for this test
                return false;
            }
        };

        // Initially the policy must not be started
        assertFalse("Policy should not be started before start()", policy.isStarted());

        // After calling start() it must report started
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // After calling stop() it must report not started again
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
