package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link RollingFileAppender#subAppend(Object)}.
 * The test verifies that a protected {@code subAppend} call actually writes the
 * supplied event to the underlying file.
 */
public class RollingFileAppender_subAppend_6_STest {

    /**
     * A concrete subclass that exposes the protected {@code subAppend} method
     * via a public wrapper.
     */
    private static class TestRollingFileAppender extends RollingFileAppender<String> {
        void publicSubAppend(String event) {
            super.subAppend(event);
        }
    }

    @Test
    public void testSubAppend() throws Exception {
        // Create a temporary file that will be used by the appender.
        File tempFile = File.createTempFile("rollingFileAppenderTest", ".log");
        tempFile.deleteOnExit();

        // Configure the appender.
        TestRollingFileAppender appender = new TestRollingFileAppender();
        appender.setContext(new ContextBase());   // provide a valid Context instance
        appender.setName("TEST");
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);               // start with a clean file
        appender.start();                        // initialise internal resources

        // Ensure the appender started correctly.
        assertTrue(appender.isStarted());

        // Write a simple string event.
        String message = "Hello, RollingFileAppender!";
        appender.publicSubAppend(message);

        // Stop the appender to flush/close the file.
        appender.stop();

        // Verify that the file now contains the message.
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertTrue("File should contain the logged message", fileContent.contains(message));
    }
}
