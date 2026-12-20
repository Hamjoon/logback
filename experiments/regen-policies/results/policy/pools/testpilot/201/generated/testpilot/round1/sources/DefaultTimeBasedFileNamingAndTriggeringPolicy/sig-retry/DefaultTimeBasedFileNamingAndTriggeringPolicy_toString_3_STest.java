package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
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
        // Create the policy instance
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // Provide a minimal context required for start()
        policy.setContext(new ContextBase());

        // Configure a file name pattern so that the toString() output can be verified
        String pattern = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, policy.getContext());
        policy.setFileNamePattern(fileNamePattern);

        // Start the policy (required before toString() reflects the configuration)
        policy.start();

        // Invoke toString()
        String description = policy.toString();

        // Basic sanity checks
        assertNotNull("toString() should not return null", description);
        assertThat("toString() should contain the class name and the configured pattern",
                description,
                Matchers.allOf(
                        Matchers.containsString("DefaultTimeBasedFileNamingAndTriggeringPolicy"),
                        Matchers.containsString(pattern)
                ));

        // Clean up
        policy.stop();
    }
}
