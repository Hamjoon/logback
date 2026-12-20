package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link TimeBasedRollingPolicy#setMaxHistory(int)}.
 * The test verifies that the internal {@code maxHistory} field is correctly
 * updated when the setter is invoked.
 */
public class TimeBasedRollingPolicy_setMaxHistory_11_SBTest {

    @Test
    public void testSetMaxHistory() throws Exception {
        // Create a raw instance of the policy (the generic type is irrelevant for this test)
        TimeBasedRollingPolicy<?> policy = new TimeBasedRollingPolicy<>();

        // Set a specific maxHistory value
        int expected = 7;
        policy.setMaxHistory(expected);

        // Use reflection to access the private 'maxHistory' field
        Field maxHistoryField = TimeBasedRollingPolicy.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        int actual = (int) maxHistoryField.get(policy);

        // Verify that the field was updated correctly
        assertEquals("maxHistory should be set to the value passed to setMaxHistory()", expected, actual);
    }
}
