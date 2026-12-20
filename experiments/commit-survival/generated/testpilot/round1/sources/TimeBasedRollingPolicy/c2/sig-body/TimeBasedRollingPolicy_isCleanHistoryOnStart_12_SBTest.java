package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedRollingPolicy#isCleanHistoryOnStart()}.
 */
public class TimeBasedRollingPolicy_isCleanHistoryOnStart_12_SBTest {

    @Test
    public void testIsCleanHistoryOnStart() throws Exception {
        // Create a raw instance of the policy (the generic type is irrelevant for this test)
        TimeBasedRollingPolicy<?> policy = new TimeBasedRollingPolicy<>();

        // Access the private field 'cleanHistoryOnStart' via reflection
        Field cleanHistoryField = TimeBasedRollingPolicy.class.getDeclaredField("cleanHistoryOnStart");
        cleanHistoryField.setAccessible(true);

        // Scenario 1: cleanHistoryOnStart = true
        cleanHistoryField.setBoolean(policy, true);
        assertTrue("isCleanHistoryOnStart() should return true when the field is set to true",
                policy.isCleanHistoryOnStart());

        // Scenario 2: cleanHistoryOnStart = false
        cleanHistoryField.setBoolean(policy, false);
        assertFalse("isCleanHistoryOnStart() should return false when the field is set to false",
                policy.isCleanHistoryOnStart());
    }
}
