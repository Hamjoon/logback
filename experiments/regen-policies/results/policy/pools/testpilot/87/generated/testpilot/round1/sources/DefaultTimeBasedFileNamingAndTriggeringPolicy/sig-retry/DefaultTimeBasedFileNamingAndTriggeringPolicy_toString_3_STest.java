package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#toString()}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: create a mock Context and a policy instance
        Context mockContext = Mockito.mock(Context.class);
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // Set the context and a simple file name pattern
        policy.setContext(mockContext);
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
        policy.setFileNamePattern(pattern);

        // Start the policy so that internal state is initialised (toString may depend on it)
        policy.start();

        // Act: obtain the string representation
        String description = policy.toString();

        // Assert: the description should not be null and must contain the class name
        // and the pattern we configured.
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the class name",
                description, Matchers.containsString("DefaultTimeBasedFileNamingAndTriggeringPolicy"));
        assertThat("toString() should contain the configured pattern",
                description, Matchers.containsString("log-%d{yyyy-MM-dd}.txt"));
    }
}
