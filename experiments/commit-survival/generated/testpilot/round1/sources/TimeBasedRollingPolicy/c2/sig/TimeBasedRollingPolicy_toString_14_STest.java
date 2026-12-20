package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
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
        // Arrange: create a policy and configure a file name pattern
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");

        // Act: obtain the string representation
        String description = policy.toString();

        // Assert: the description is non‑null and contains expected fragments
        assertNotNull("toString() must not return null", description);
        assertThat(description, Matchers.containsString("TimeBasedRollingPolicy"));
        assertThat(description, Matchers.containsString("log-%d{yyyy-MM-dd}.txt"));
    }
}
