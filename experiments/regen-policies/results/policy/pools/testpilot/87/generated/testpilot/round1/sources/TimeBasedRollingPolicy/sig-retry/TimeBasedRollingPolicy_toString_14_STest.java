package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link TimeBasedRollingPolicy#toString()} and the file name pattern handling.
 */
public class TimeBasedRollingPolicy_toString_14_STest {

    @Test
    public void testToStringAndFileNamePattern() {
        // Create a TimeBasedRollingPolicy instance and configure a file name pattern.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        String pattern = "test-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);

        // Verify that the string representation contains the class name (the default
        // Object.toString implementation includes the simple class name).
        String description = policy.toString();
        assertThat(description, Matchers.containsString("TimeBasedRollingPolicy"));

        // Verify that the configured pattern is stored correctly.
        // getFileNamePattern() returns a FileNamePattern whose toString() yields the pattern.
        assertThat(policy.getFileNamePattern().toString(), Matchers.equalTo(pattern));
    }
}
