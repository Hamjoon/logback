package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.resolver.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link FileAppender#openFile(String)} method.
 */
public class FileAppender_openFile_9_SDTest {

    @Test
    public void testOpenFile() throws Exception {
        // Create a temporary directory for the log file
        Path tempDir = Files.createTempDirectory("logback-test");
        File logFile = new File(tempDir.toFile(), "test.log");

        // Ensure the file does not exist before the test
        assertFalse("Log file should not exist before openFile()", logFile.exists());

        // Initialise the appender
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setAppend(false); // overwrite any existing file

        // Invoke the method under test
        appender.openFile(logFile.getAbsolutePath());

        // Verify that the file has been created
        assertTrue("Log file should be created by openFile()", logFile.exists());

        // Verify that the output stream is a ResilientFileOutputStream
        assertThat(appender.getOutputStream(),
                Matchers.instanceOf(ch.qos.logback.core.resilience.ResilientFileOutputStream.class));

        // Write a simple message through the output stream
        String message = "hello";
        appender.getOutputStream().write(message.getBytes());
        appender.getOutputStream().flush();

        // Read back the content to ensure it was written correctly
        String fileContent = new String(Files.readAllBytes(logFile.toPath()));
        assertEquals("Content written to the file should match", message, fileContent);

        // Clean up: stop the appender (closes the stream) and delete temporary files
        appender.stop();
        Files.deleteIfExists(logFile.toPath());
        Files.deleteIfExists(tempDir);
    }
}
