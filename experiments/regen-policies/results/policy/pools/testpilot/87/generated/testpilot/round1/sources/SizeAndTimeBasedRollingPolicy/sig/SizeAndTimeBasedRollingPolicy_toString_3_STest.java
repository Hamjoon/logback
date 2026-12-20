package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link SizeAndTimeBasedRollingPolicy#toString()} implementation.
 */
public class SizeAndTimeBasedRollingPolicy_toString_3_STest {

    @Test
    public void testToString() {
        // Create the policy instance (generic type is irrelevant for toString)
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Mock a Context – the policy requires a context but we do not need any real behaviour.
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Configure the essential properties that appear in the toString output.
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log";
        policy.setFileNamePattern(pattern);

        FileSize maxSize = FileSize.valueOf("5MB");
        policy.setMaxFileSize(maxSize);

        // The policy does not need to be started for toString() to work; we just invoke it.
        String description = policy.toString();

        // Basic sanity checks.
        assertNotNull("toString() must not return null", description);
        assertThat("Description should contain the file name pattern",
                description, Matchers.containsString(pattern));
        assertThat("Description should contain the max file size",
                description, Matchers.containsString("5MB"));
    }
}
