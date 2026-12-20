package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link TimeBasedRollingPolicy#toString()}.
 */
public class TimeBasedRollingPolicy_toString_14_STest {

    @Test
    public void testToString() {
        // Create a TimeBasedRollingPolicy instance and configure a file name pattern.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Obtain the string representation.
        String description = policy.toString();

        // Verify that the description contains the class name and the configured pattern.
        assertThat(description, Matchers.allOf(
                Matchers.containsString("TimeBasedRollingPolicy"),
                Matchers.containsString("test-%d{yyyy-MM-dd}.log")
        ));
    }
}
