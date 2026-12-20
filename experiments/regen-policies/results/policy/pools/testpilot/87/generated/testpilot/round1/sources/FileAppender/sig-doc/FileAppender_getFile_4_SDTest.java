package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link FileAppender#getFile()}.
 */
public class FileAppender_getFile_4_SDTest {

    @Test
    public void testGetFile() throws Exception {
        // Create a FileAppender instance (generic type is not relevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Before any configuration the file name must be null
        assertNull("File name should be null before it is set", appender.getFile());

        // Prepare a temporary file path
        File tempFile = File.createTempFile("logback-test", ".log");
        String tempPath = tempFile.getAbsolutePath();

        // Configure the appender
        appender.setFile(tempPath);
        // A context is required for the start() method
        appender.setContext(ContextUtil.getContextBase());
        appender.start();

        // After start the getter must return the exact path that was set
        assertEquals("Getter should return the path that was configured", tempPath, appender.getFile());

        // Clean‑up
        appender.stop();
        assertTrue("Temporary file should be deletable", tempFile.delete());
    }
}
