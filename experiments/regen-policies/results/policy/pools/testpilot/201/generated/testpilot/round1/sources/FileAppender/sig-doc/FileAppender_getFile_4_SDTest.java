package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_SDTest {

    @Test
    public void testGetFile() {
        // Create a FileAppender instance (generic type can be Object)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the file property should be null
        assertNull("File should be null before it is set", appender.getFile());

        // Set a file name and verify that getFile returns the same value
        String expectedFile = "target/test-output.log";
        appender.setFile(expectedFile);
        assertEquals("getFile should return the value set via setFile", expectedFile, appender.getFile());

        // Changing the file name should be reflected immediately
        String newFile = "target/another-output.log";
        appender.setFile(newFile);
        assertEquals("getFile should reflect the most recent setFile call", newFile, appender.getFile());
    }
}
