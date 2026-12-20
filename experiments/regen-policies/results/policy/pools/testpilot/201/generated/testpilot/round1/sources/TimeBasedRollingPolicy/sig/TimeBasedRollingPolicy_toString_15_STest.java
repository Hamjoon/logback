package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link TimeBasedRollingPolicy#toString()} implementation.
 * The test verifies that the string representation contains the
 * configured file name pattern and starts with the policy class name.
 */
public class TimeBasedRollingPolicy_toString_15_STest {

    @Test
    public void testToString() {
        // Arrange: create a policy and configure a file name pattern
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        String pattern = "test-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);

        // Act: obtain the string representation
        String representation = policy.toString();

        // Assert: the representation should contain the pattern and start with the class name
        assertThat(representation, Matchers.startsWith(TimeBasedRollingPolicy.class.getSimpleName()));
        assertThat(representation, Matchers.containsString(pattern));
    }
}
