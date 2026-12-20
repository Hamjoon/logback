package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedRollingPolicy#setCleanHistoryOnStart(boolean)}.
 */
public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_SDTest {

    @Test
    public void testSetCleanHistoryOnStart() throws Exception {
        // Create a policy instance (generic type argument is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Access the private field that stores the flag
        Field cleanHistoryField = TimeBasedRollingPolicy.class.getDeclaredField("cleanHistoryOnStart");
        cleanHistoryField.setAccessible(true);

        // Verify the default value is false
        boolean defaultValue = (boolean) cleanHistoryField.get(policy);
        assertThat("Default cleanHistoryOnStart should be false", defaultValue, is(false));

        // Set the flag to true and verify the internal state changes
        policy.setCleanHistoryOnStart(true);
        boolean afterTrue = (boolean) cleanHistoryField.get(policy);
        assertThat("cleanHistoryOnStart should be true after setter call with true", afterTrue, is(true));

        // Set the flag back to false and verify again
        policy.setCleanHistoryOnStart(false);
        boolean afterFalse = (boolean) cleanHistoryField.get(policy);
        assertThat("cleanHistoryOnStart should be false after setter call with false", afterFalse, is(false));
    }
}
