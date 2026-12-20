package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.File;
import org.junit.Test;
import static org.junit.Assert.*;

public class TriggeringPolicyBase_stop_2_STest {

    @Test
    public void testStop() {
        // Create a minimal concrete implementation of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // No triggering logic needed for this test
                return false;
            }
        };

        // Ensure the policy can be started (sets the internal started flag)
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // Invoke stop() – the method under test
        policy.stop();

        // Verify that the started flag has been cleared
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
