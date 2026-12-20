package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_STest {

    @Test
    public void testGetFile() {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default, no file is configured, so getFile() should return null
        assertNull("File should be null before any configuration", appender.getFile());

        // Configure a file path and verify that getFile() returns the same value
        String firstPath = "target/testGetFile.log";
        appender.setFile(firstPath);
        assertEquals("File path should match the one set via setFile()", firstPath, appender.getFile());

        // Change the file path and verify that getFile() reflects the new value
        String secondPath = "target/anotherTestGetFile.log";
        appender.setFile(secondPath);
        assertEquals("File path should be updated after calling setFile() again", secondPath, appender.getFile());
    }
}
