package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.File;
import java.io.IOException;

/**
 * Test class for {@link FileAppender#getFile()}.
 */
public class FileAppender_getFile_4_STest {

    @Test
    public void testGetFile() throws IOException {
        // Create a fresh FileAppender instance (raw type is sufficient for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // Initially, no file has been set – getFile() should return null
        assertNull("File should be null before any configuration", appender.getFile());

        // Create a temporary file to use as the log destination
        File tempFile = File.createTempFile("logback-test", ".log");
        try {
            String expectedPath = tempFile.getAbsolutePath();

            // Configure the appender with the temporary file path
            appender.setFile(expectedPath);

            // Verify that getFile() now returns the exact path that was set
            assertEquals("getFile() should return the path that was set via setFile()", expectedPath, appender.getFile());

            // Reset the file to null and verify that getFile() reflects the change
            appender.setFile(null);
            assertNull("File should be null after resetting with setFile(null)", appender.getFile());
        } finally {
            // Clean up the temporary file regardless of test outcome
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }
}
