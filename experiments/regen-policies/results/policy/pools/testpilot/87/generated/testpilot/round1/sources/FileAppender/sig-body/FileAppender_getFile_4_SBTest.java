package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_SBTest {

    @Test
    public void testGetFile() {
        // Create a FileAppender instance (generic type is not relevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default no file has been configured
        assertNull("File name should be null before any configuration", appender.getFile());

        // Set a file name and verify that getFile() returns the same value
        String firstPath = "target/testGetFile.log";
        appender.setFile(firstPath);
        assertEquals("getFile() should return the file name that was set", firstPath, appender.getFile());

        // Change the file name and verify that the getter reflects the new value
        String secondPath = "target/anotherTestGetFile.log";
        appender.setFile(secondPath);
        assertEquals("getFile() should reflect the most recent file name set", secondPath, appender.getFile());
    }
}
