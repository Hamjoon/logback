package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#toString()}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: create and configure the policy
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(new ContextBase());

        String pattern = "log-%d{yyyy-MM-dd}.txt";
        // The policy expects a {@link FileNamePattern}, not a raw String.
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, null);
        policy.setFileNamePattern(fileNamePattern);

        policy.start();

        // Act: obtain the string representation
        String description = policy.toString();

        // Assert: the description is non‑null and contains expected information
        assertNotNull("toString() should not return null", description);
        assertThat(description, Matchers.allOf(
                Matchers.containsString("DefaultTimeBasedFileNamingAndTriggeringPolicy"),
                Matchers.containsString(pattern)
        ));

        // Clean up
        policy.stop();
    }
}
