package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_SBDTest {

    @Test
    public void testGetFile() {
        // Create a FileAppender instance (raw type is fine for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the file name should be null
        assertNull("File name should be null before it is set", appender.getFile());

        // Set a file name and verify that getFile returns the same value
        String firstPath = "test1.log";
        appender.setFile(firstPath);
        assertEquals("getFile should return the file name that was set", firstPath, appender.getFile());

        // Change the file name and verify that getFile reflects the new value
        String secondPath = "test2.log";
        appender.setFile(secondPath);
        assertEquals("getFile should return the updated file name", secondPath, appender.getFile());
    }
}
