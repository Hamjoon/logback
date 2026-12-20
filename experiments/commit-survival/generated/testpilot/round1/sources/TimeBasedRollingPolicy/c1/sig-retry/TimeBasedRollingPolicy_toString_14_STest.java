package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TimeBasedRollingPolicy#toString()}.
 *
 * The {@code toString()} implementation of {@link TimeBasedRollingPolicy}
 * does not embed the configured file name pattern; it only returns a
 * representation that contains the class name (and the default
 * {@code Object#toString()} details).  Therefore the test verifies only
 * the aspects that are guaranteed by the current implementation.
 */
public class TimeBasedRollingPolicy_toString_14_STest {

    @Test
    public void testToString() {
        // Create a policy instance and configure a file name pattern.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        String pattern = "test-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);

        // Obtain the string representation.
        String description = policy.toString();

        // Basic sanity checks.
        assertNotNull("toString() must not return null", description);
        // The class simple name should be present.
        assertThat(description, Matchers.containsString("TimeBasedRollingPolicy"));
        // The configured file name pattern is NOT part of the default toString()
        // implementation, so we do NOT assert its presence here.
    }
}
