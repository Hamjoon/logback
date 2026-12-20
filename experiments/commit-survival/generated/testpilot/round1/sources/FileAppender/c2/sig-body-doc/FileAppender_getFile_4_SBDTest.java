package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_SBDTest {

    @Test
    public void testGetFile() {
        // Create a FileAppender instance (generic type can be Object)
        FileAppender<Object> appender = new FileAppender<>();

        // Initially the file name should be null
        assertNull("File name should be null before it is set", appender.getFile());

        // Set a file name and verify that getFile returns the same value
        String firstPath = "target/test-output.log";
        appender.setFile(firstPath);
        assertEquals("getFile should return the file name that was set", firstPath, appender.getFile());

        // Change the file name and verify again
        String secondPath = "target/another-output.log";
        appender.setFile(secondPath);
        assertEquals("getFile should reflect the most recent file name set", secondPath, appender.getFile());
    }
}
