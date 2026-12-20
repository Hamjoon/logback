package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link TimeBasedRollingPolicy#toString()} implementation.
 * The test verifies that the string representation starts with the fully
 * qualified policy class name. The {@link TimeBasedRollingPolicy} does not
 * override {@code toString()}, therefore the default {@code Object#toString()}
 * format (e.g. {@code "c.q.l.core.rolling.TimeBasedRollingPolicy@12345678"}) is
 * expected.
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

        // Assert: the representation should start with the fully qualified class name
        String expectedStart = TimeBasedRollingPolicy.class.getName();
        assertThat(representation, Matchers.startsWith(expectedStart));
        // No further assertions on the content because the default toString does not
        // include the file name pattern.
    }
}
