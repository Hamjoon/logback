package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.File;

/**
 * Tests the {@code stop()} method of {@link TriggeringPolicyBase}.
 */
public class TriggeringPolicyBase_stop_2_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create a concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // No real triggering logic needed for this test
                return false;
            }
        };

        // Start the policy so that the internal flag is true
        policy.start();
        assertTrue("Policy should be started after start()", getStartedFlag(policy));

        // Invoke stop() and verify the internal flag becomes false
        policy.stop();
        assertFalse("Policy should not be started after stop()", getStartedFlag(policy));
    }

    /**
     * Retrieves the value of the internal start flag from {@link TriggeringPolicyBase}.
     * The field name differs between Logback versions ("started" or "start").
     */
    private static boolean getStartedFlag(TriggeringPolicyBase<?> policy) throws Exception {
        try {
            Field f = TriggeringPolicyBase.class.getDeclaredField("started");
            f.setAccessible(true);
            return f.getBoolean(policy);
        } catch (NoSuchFieldException e) {
            Field f = TriggeringPolicyBase.class.getDeclaredField("start");
            f.setAccessible(true);
            return f.getBoolean(policy);
        }
    }
}
