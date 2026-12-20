package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TriggeringPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests the {@link TriggeringPolicyBase#isStarted()} method.
 */
public class TriggeringPolicyBase_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete subclass of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // Initially the policy should not be started
        assertFalse("Policy should be not started before start() is called", policy.isStarted());

        // After calling start(), isStarted() must return true
        policy.start();
        assertTrue("Policy should be started after start() is called", policy.isStarted());

        // After calling stop(), isStarted() must return false again
        policy.stop();
        assertFalse("Policy should be not started after stop() is called", policy.isStarted());
    }
}
