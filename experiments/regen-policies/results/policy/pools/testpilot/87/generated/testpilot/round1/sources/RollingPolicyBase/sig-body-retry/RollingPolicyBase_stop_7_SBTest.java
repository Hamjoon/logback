package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link RollingPolicyBase#stop()} method.
 */
public class RollingPolicyBase_stop_7_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create a minimal concrete RollingPolicyBase implementation.
        RollingPolicyBase policy = new RollingPolicyBase() {
            @Override
            public void rollover() throws RolloverFailure {
                // no‑op
            }

            @Override
            public String getActiveFileName() {
                return null;
            }

            // No need to override setParentFileAppender – the default implementation is sufficient.
        };

        // Force the internal 'started' flag to true via reflection.
        Field startedField = RollingPolicyBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(policy, true);

        // Verify the flag is true before stop().
        assertTrue("Policy should be started before stop()", policy.isStarted());

        // Invoke the method under test.
        policy.stop();

        // After stop() the flag must be false.
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
