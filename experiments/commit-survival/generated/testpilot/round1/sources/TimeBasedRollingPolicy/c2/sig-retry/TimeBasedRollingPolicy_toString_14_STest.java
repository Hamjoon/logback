package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link TimeBasedRollingPolicy#toString()}.
 *
 * The {@code TimeBasedRollingPolicy} does not include the file name pattern in its
 * {@code toString()} implementation (it inherits the default {@code Object#toString()}
 * implementation). Therefore the test only verifies that the result is non‑null and
 * contains the class name.
 */
public class TimeBasedRollingPolicy_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange: create a policy and configure a file name pattern
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");

        // Act: obtain the string representation
        String description = policy.toString();

        // Assert: the description is non‑null and contains the class name
        assertNotNull("toString() must not return null", description);
        assertThat(description, Matchers.containsString("TimeBasedRollingPolicy"));
        // No longer expect the file name pattern to appear in the string representation
    }
}
