package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

/**
 * Fixed test for {@link SizeAndTimeBasedRollingPolicy#toString()}.
 *
 * The original test failed with a NPE because the rolling policy expects a
 * non‑null parent appender (the {@code parent} field is used during
 * {@code start()}).  We create a real {@link FileAppender} (pointing to a
 * temporary file) and set it as the parent before starting the policy.
 */
public class SizeAndTimeBasedRollingPolicy_toString_3_STest {

    @Test
    public void testToString() throws IOException {
        // Mock Context required by both the appender and the rolling policy
        Context mockContext = Mockito.mock(Context.class);

        // --------------------------------------------------------------------
        // 1. Prepare a real FileAppender (the policy's parent) – this avoids the
        //    NullPointerException that occurs when the policy tries to access
        //    its parent during start().
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();

        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(mockContext);
        appender.setFile(tempFile.getAbsolutePath());
        appender.start();                     // initialise the appender

        // --------------------------------------------------------------------
        // 2. Configure the SizeAndTimeBasedRollingPolicy
        // --------------------------------------------------------------------
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setContext(mockContext);
        policy.setParent(appender);            // <-- crucial step
        policy.setFileNamePattern("mylog-%d{yyyy-MM-dd}.%i.log");
        policy.setMaxFileSize(FileSize.valueOf("5MB"));
        policy.setMaxHistory(7);
        policy.setTotalSizeCap(FileSize.valueOf("100MB"));

        // Start the policy – now it can safely query its parent
        policy.start();

        // --------------------------------------------------------------------
        // 3. Verify the string representation
        // --------------------------------------------------------------------
        String description = policy.toString();

        // The description must contain the class name and the configured pattern
        assertThat(description, Matchers.allOf(
                Matchers.containsString("SizeAndTimeBasedRollingPolicy"),
                Matchers.containsString("mylog-%d{yyyy-MM-dd}.%i.log")
        ));

        // It must not contain the literal "null"
        assertFalse("toString() should not contain 'null'", description.contains("null"));
    }
}
