package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_SBTest {

    @Test
    public void testSetCleanHistoryOnStart() throws Exception {
        // Create a raw instance of the policy (type parameter is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (should be false)
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("cleanHistoryOnStart");
        field.setAccessible(true);
        assertFalse("Default cleanHistoryOnStart should be false", (Boolean) field.get(policy));

        // Set to true and verify
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setting true", (Boolean) field.get(policy));

        // Set back to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setting false", (Boolean) field.get(policy));
    }
}
