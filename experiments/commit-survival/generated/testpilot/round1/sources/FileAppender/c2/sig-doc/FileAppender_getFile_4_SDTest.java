package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_SDTest {

    @Test
    public void testGetFile() {
        // Create a FileAppender instance (generic type is not relevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the file property should be null
        assertNull("File should be null before it is set", appender.getFile());

        // Set a file name and verify that getFile returns the same value
        String expectedFile = "target/test-output.log";
        appender.setFile(expectedFile);
        assertEquals("getFile should return the value set via setFile", expectedFile, appender.getFile());

        // Reset the file property to null and verify again
        appender.setFile(null);
        assertNull("File should be null after being reset to null", appender.getFile());
    }
}
