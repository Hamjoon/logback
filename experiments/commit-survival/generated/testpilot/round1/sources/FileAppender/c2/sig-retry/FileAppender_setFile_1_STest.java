package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link FileAppender#setFile(String)}.
 */
public class FileAppender_setFile_1_STest {

    @Test
    public void testSetFile() throws Exception {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Initially the file name should be null
        assertNull("File name should be null before any call to setFile()", appender.getFile());

        // Create a temporary file to use as the target log file
        File temp = File.createTempFile("logback-test", ".log");
        temp.deleteOnExit();
        String tempPath = temp.getAbsolutePath();

        // Set the file name
        appender.setFile(tempPath);

        // The public getter must return the same path that was set
        assertEquals("Getter should return the path supplied to setFile()", tempPath, appender.getFile());

        // Reset the file name to null and verify the getter is cleared
        appender.setFile(null);
        assertNull("Getter should return null after setting file to null", appender.getFile());
    }
}
