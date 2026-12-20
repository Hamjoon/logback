package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;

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

        // Verify the protected 'file' field holds a File with the same absolute path
        Field fileField = FileAppender.class.getDeclaredField("file");
        fileField.setAccessible(true);
        File internalFile = (File) fileField.get(appender);
        assertNotNull("Internal File field must not be null after setFile()", internalFile);
        assertEquals("Internal File must have the same absolute path as the supplied string",
                tempPath, internalFile.getAbsolutePath());

        // Reset the file name to null and verify both the getter and the internal field are cleared
        appender.setFile(null);
        assertNull("Getter should return null after setting file to null", appender.getFile());
        File clearedInternalFile = (File) fileField.get(appender);
        assertNull("Internal File field must be null after setFile(null)", clearedInternalFile);
    }
}
