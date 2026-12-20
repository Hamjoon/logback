package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class RollingFileAppender_setFile_3_SBTest {

    /**
     * A small concrete subclass of {@link RollingFileAppender} that records every call to
     * {@code addError}.  This avoids the need to rely on Mockito spying on a protected
     * method (which can miss overloads such as {@code addError(String, Throwable)}).
     */
    private static class TestableRollingFileAppender<E> extends RollingFileAppender<E> {
        private final List<String> capturedErrors = new ArrayList<>();

        @Override
        protected void addError(String msg) {
            capturedErrors.add(msg);
        }

        @Override
        protected void addError(String msg, Throwable ex) {
            // The message is what we care about for the test.
            capturedErrors.add(msg);
        }

        List<String> getCapturedErrors() {
            return capturedErrors;
        }
    }

    @Test
    public void testSetFile() {
        // Use the concrete testable subclass instead of a Mockito spy.
        TestableRollingFileAppender<Object> appender = new TestableRollingFileAppender<>();

        // Install a mock RollingPolicy – this puts the appender into the state that
        // should trigger the error handling in setFile(String)
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(mockPolicy);

        // Call setFile with a non‑null value; according to the source this must log two errors
        String testFile = "target/test.log";
        appender.setFile(testFile);

        // Capture the error messages that the appender added
        List<String> capturedErrors = appender.getCapturedErrors();

        // Verify that exactly two error messages were added
        assertEquals("Two error messages should have been added", 2, capturedErrors.size());

        // One message must contain the explicit validation text
        boolean containsValidation = capturedErrors.stream()
                .anyMatch(msg -> msg.contains(
                        "File property must be set before any triggeringPolicy or rollingPolicy properties"));
        assertTrue("Missing validation error message", containsValidation);

        // The other message must contain the “more info” URL prefix
        boolean containsMoreInfo = capturedErrors.stream()
                .anyMatch(msg -> msg.contains("For more information see"));
        assertTrue("Missing more‑info error message", containsMoreInfo);

        // Finally, ensure that the file name was still set on the appender (super.setFile was called)
        assertEquals("The file name should be stored on the appender", testFile, appender.getFile());
    }
}
