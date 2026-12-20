package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileAppender#getFile()}.
 */
public class FileAppender_getFile_4_STest {

    @Test
    public void testGetFile() throws IOException {
        // Create a FileAppender instance (generic type is not relevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Give it a minimal context – required for internal checks when a file is set
        appender.setContext(new ContextBase());

        // 1) Before any file is configured, getFile() should return null
        assertNull("File should be null before it is set", appender.getFile());

        // 2) Create a temporary file and set it on the appender
        File temp = File.createTempFile("logback-test-", ".log");
        try {
            String expectedPath = temp.getAbsolutePath();
            appender.setFile(expectedPath);   // this also opens the file internally

            // 3) Verify that getFile() now returns the exact path we supplied
            assertEquals("getFile() should return the path that was set", expectedPath, appender.getFile());
        } finally {
            // Clean up the temporary file – the appender may have already opened it,
            // so we stop the appender first to release the handle.
            appender.stop();
            if (temp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
            }
        }
    }
}
