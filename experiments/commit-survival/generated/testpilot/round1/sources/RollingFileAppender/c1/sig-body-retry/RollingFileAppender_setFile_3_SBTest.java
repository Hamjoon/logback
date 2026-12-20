package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link RollingFileAppender#setFile(String)}.
 */
public class RollingFileAppender_setFile_3_SBTest {

    /**
     * A concrete subclass of {@link RollingFileAppender} that records error messages
     * instead of delegating them to the status manager. This makes the errors observable
     * from the test code.
     */
    private static class TestAppender extends RollingFileAppender<String> {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    @Test
    public void testSetFile() {
        // Create a RollingFileAppender that records error messages instead of sending them to the status manager.
        TestAppender appender = new TestAppender();

        // -----------------------------------------------------------------
        // 1. Verify normal behaviour when no policy is set.
        // -----------------------------------------------------------------
        appender.setFile("normal.log");
        // No error should be recorded.
        assertTrue("No errors expected when no policy is set", appender.getErrorMessages().isEmpty());
        // The file name should be stored by the superclass (FileAppender).
        assertEquals("normal.log", appender.getFile());

        // -----------------------------------------------------------------
        // 2. Set a rolling policy *before* calling setFile and invoke setFile again.
        //    According to the implementation an error must be added.
        // -----------------------------------------------------------------
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(mockRollingPolicy);

        // Clear previously recorded errors to isolate this step.
        appender.getErrorMessages().clear();

        // Call setFile with a non‑null value – this should trigger the error handling.
        appender.setFile("late.log");

        // The error list must contain the specific message about late file configuration.
        assertThat("Expected at least one error message",
                appender.getErrorMessages(),
                Matchers.hasSize(Matchers.greaterThanOrEqualTo(1)));
        assertThat("Error message should mention the file property must be set before policies",
                appender.getErrorMessages().get(0),
                Matchers.containsString("File property must be set before any triggeringPolicy or rollingPolicy properties"));

        // The file name is still set (super.setFile is always called).
        assertEquals("late.log", appender.getFile());

        // -----------------------------------------------------------------
        // 3. When the file argument is null, no error must be added even if a policy exists.
        // -----------------------------------------------------------------
        appender.getErrorMessages().clear();
        appender.setFile(null);
        assertTrue("No errors expected when file argument is null", appender.getErrorMessages().isEmpty());
        // The internal file reference should now be null.
        assertNull("File should be null after setting null", appender.getFile());
    }
}
