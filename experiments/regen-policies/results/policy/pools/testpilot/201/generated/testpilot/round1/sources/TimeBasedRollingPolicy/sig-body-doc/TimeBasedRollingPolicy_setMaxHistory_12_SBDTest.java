package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link TimeBasedRollingPolicy#setMaxHistory(int)}.
 */
public class TimeBasedRollingPolicy_setMaxHistory_12_SBDTest {

    @Test
    public void testSetMaxHistory() throws Exception {
        // Arrange: create a policy instance
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Act: set a specific maxHistory value
        int expectedMaxHistory = 15;
        policy.setMaxHistory(expectedMaxHistory);

        // Assert: the private field "maxHistory" must contain the value we set
        Field maxHistoryField = TimeBasedRollingPolicy.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        int actualMaxHistory = (int) maxHistoryField.get(policy);

        assertEquals("maxHistory should be set to the value passed to setMaxHistory",
                expectedMaxHistory, actualMaxHistory);
    }
}
