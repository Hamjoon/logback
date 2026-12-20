package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_STest {

    @Test
    public void testSetCleanHistoryOnStart() throws Exception {
        // Create a fresh instance of the policy (generic type can be Object)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Access the private field that stores the flag
        Field cleanHistoryField = TimeBasedRollingPolicy.class.getDeclaredField("cleanHistoryOnStart");
        cleanHistoryField.setAccessible(true);

        // Verify the default value (should be false)
        assertFalse("Default cleanHistoryOnStart should be false", (Boolean) cleanHistoryField.get(policy));

        // Set the flag to true and verify
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setting true", (Boolean) cleanHistoryField.get(policy));

        // Set the flag back to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setting false", (Boolean) cleanHistoryField.get(policy));
    }
}
