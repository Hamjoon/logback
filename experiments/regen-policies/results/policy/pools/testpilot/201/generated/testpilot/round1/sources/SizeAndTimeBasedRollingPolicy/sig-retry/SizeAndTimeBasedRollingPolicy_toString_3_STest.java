package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SizeAndTimeBasedRollingPolicy#toString()} implementation.
 *
 * The original test expected a custom string representation that includes the
 * configured file name pattern, max file size and total size cap.  The
 * {@code SizeAndTimeBasedRollingPolicy} class does not override {@code toString()},
 * therefore the default {@code Object#toString()} implementation is used, which
 * yields a string such as {@code "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@<hash>"}.
 *
 * This fixed test verifies the actual behaviour: the string is non‑null and
 * contains the simple class name of the policy.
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
        // The default implementation includes the class name.
        assertThat(description, Matchers.containsString(
                SizeAndTimeBasedRollingPolicy.class.getSimpleName()));
    }
}
