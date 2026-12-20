package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SizeAndTimeBasedRollingPolicy#toString()} implementation.
 */
public class SizeAndTimeBasedRollingPolicy_toString_3_STest {

    @Test
    public void testToString() {
        // Create a policy instance and configure it with recognizable values.
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.gz");
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("1GB"));

        // Obtain the string representation.
        String description = policy.toString();

        // Basic sanity checks.
        assertNotNull("toString() must not return null", description);
        assertThat(description, Matchers.containsString("log-%d{yyyy-MM-dd}.%i.gz"));
        assertThat(description, Matchers.containsString("10MB"));
        assertThat(description, Matchers.containsString("1GB"));
    }
}
