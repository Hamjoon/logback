package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Test for {@link FileAppender#setFile(String)}.
 */
public class FileAppender_setFile_1_STest {

    @Test
    public void testSetFile() throws Exception {
        // Create a temporary directory and file path
        Path tempDir = Files.createTempDirectory("logback-test");
        Path tempFile = tempDir.resolve("test.log");

        // Instantiate the appender and give it a context (required for internal checks)
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());

        // Call the method under test
        appender.setFile(tempFile.toString());

        // Verify that the file name was stored correctly
        assertEquals("File name should be stored in the appender", tempFile.toString(), appender.getFile());

        // Starting the appender should create the underlying file
        appender.start();
        assertTrue("File should be created after appender.start()", Files.exists(tempFile));

        // Clean up
        appender.stop();
        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(tempDir);
    }
}
