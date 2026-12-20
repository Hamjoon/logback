package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_SBDTest {

    @Test
    public void testGetFile() {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Initially, no file has been set – getFile() should return null
        assertNull("File name should be null before it is set", appender.getFile());

        // Set a file name and verify that getFile() returns the same value
        String expectedFileName = "test-output.log";
        appender.setFile(expectedFileName);
        assertEquals("File name returned by getFile() should match the value set via setFile()",
                     expectedFileName, appender.getFile());
    }
}
