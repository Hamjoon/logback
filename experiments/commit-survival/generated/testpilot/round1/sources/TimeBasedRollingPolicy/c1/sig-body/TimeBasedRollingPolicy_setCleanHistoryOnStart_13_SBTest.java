package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedRollingPolicy#setCleanHistoryOnStart(boolean)}.
 */
public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_SBTest {

    @Test
    public void testSetCleanHistoryOnStart() throws Exception {
        // Create a policy instance (generic type parameter is not relevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Set the flag to true and verify via reflection
        policy.setCleanHistoryOnStart(true);
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("cleanHistoryOnStart");
        field.setAccessible(true);
        assertTrue("cleanHistoryOnStart should be true after setter call", (Boolean) field.get(policy));

        // Set the flag to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setter call", (Boolean) field.get(policy));
    }
}
