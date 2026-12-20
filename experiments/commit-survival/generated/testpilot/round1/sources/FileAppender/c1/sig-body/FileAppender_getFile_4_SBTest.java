package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_SBTest {

    @Test
    public void testGetFile() {
        // Create a FileAppender instance (raw type is acceptable for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // Initially, no file has been set, so getFile() should return null
        assertNull("File name should be null before it is set", appender.getFile());

        // Define a test file name
        String testFileName = "target/test.log";

        // Set the file name on the appender
        appender.setFile(testFileName);

        // Verify that getFile() returns the same name that was set
        assertEquals("getFile() should return the file name that was set", testFileName, appender.getFile());
    }
}
