package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_SBTest {

    @Test
    public void testGetFile() {
        // Create a concrete instance of FileAppender (generic type can be Object)
        FileAppender<Object> appender = new FileAppender<>();

        // Before any configuration the file name should be null
        assertNull("File name should be null before it is set", appender.getFile());

        // Set a file name and verify that getFile() returns the same value
        String expectedFileName = "test.log";
        appender.setFile(expectedFileName);
        assertEquals("File name returned by getFile() should match the value set via setFile()",
                     expectedFileName, appender.getFile());
    }
}
