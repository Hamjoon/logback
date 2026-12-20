package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link TriggeringPolicyBase#isStarted()}.
 */
public class TriggeringPolicyBase_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete subclass of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file) {
                // Dummy implementation – not relevant for this test
                return false;
            }
        };

        // Initially the policy must not be started
        assertFalse("Policy should be not started before start()", policy.isStarted());

        // After calling start(), isStarted() must return true
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());

        // After calling stop(), isStarted() must return false again
        policy.stop();
        assertFalse("Policy should be not started after stop()", policy.isStarted());
    }
}
