package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileAppender#getFile()}.
 */
public class FileAppender_getFile_4_SBTest {

    @Test
    public void testGetFile() throws IOException {
        // Create a concrete FileAppender instance (raw type is fine for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // Initially no file is configured
        assertNull("File name should be null before configuration", appender.getFile());

        // Provide a minimal context to avoid NPEs inside the appender
        appender.setContext(new ContextBase());

        // Use a temporary file so that the appender can actually start without I/O errors
        Path tempFile = Files.createTempFile("logback-test-", ".log");
        String tempFilePath = tempFile.toAbsolutePath().toString();

        // Configure the appender with the temporary file
        appender.setFile(tempFilePath);
        appender.start();   // triggers internal initialization (e.g., opening the file)

        // Verify that getFile() returns the exact path that was set
        assertEquals("getFile() should return the configured file name", tempFilePath, appender.getFile());

        // Clean up
        appender.stop();
        Files.deleteIfExists(tempFile);
    }
}
