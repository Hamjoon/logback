package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RollingPolicy;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class RollingFileAppender_setFile_3_SBTest {

    @Test
    public void testSetFile() {
        // Create a real appender and spy on it so we can capture calls to addError()
        RollingFileAppender<Object> realAppender = new RollingFileAppender<>();
        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> appender = Mockito.spy(realAppender);

        // Capture the error messages that the appender adds
        List<String> capturedErrors = new ArrayList<>();
        Mockito.doAnswer(invocation -> {
            capturedErrors.add(invocation.getArgument(0));
            return null;
        }).when(appender).addError(Mockito.anyString());

        // Install a mock RollingPolicy – this puts the appender into the state that
        // should trigger the error handling in setFile(String)
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        appender.setRollingPolicy(mockPolicy);

        // Call setFile with a non‑null value; according to the source this must log two errors
        String testFile = "target/test.log";
        appender.setFile(testFile);

        // Verify that exactly two error messages were added
        assertEquals("Two error messages should have been added", 2, capturedErrors.size());

        // One message must contain the explicit validation text
        boolean containsValidation = capturedErrors.stream()
                .anyMatch(msg -> msg.contains("File property must be set before any triggeringPolicy or rollingPolicy properties"));
        assertTrue("Missing validation error message", containsValidation);

        // The other message must contain the “more info” URL prefix
        boolean containsMoreInfo = capturedErrors.stream()
                .anyMatch(msg -> msg.contains("For more information see"));
        assertTrue("Missing more‑info error message", containsMoreInfo);

        // Finally, ensure that the file name was still set on the appender (super.setFile was called)
        assertEquals("The file name should be stored on the appender", testFile, appender.getFile());
    }
}
