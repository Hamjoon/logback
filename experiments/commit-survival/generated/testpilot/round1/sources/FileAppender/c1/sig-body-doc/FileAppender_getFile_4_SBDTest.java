package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_SBDTest {

    @Test
    public void testGetFile() {
        // Create a FileAppender instance (raw type to avoid generic boilerplate)
        FileAppender<Object> appender = new FileAppender<>();

        // Initially the file name should be null
        assertNull("File name should be null before any configuration", appender.getFile());

        // Set a file name and verify that getFile returns the same value
        String firstFile = "first.log";
        appender.setFile(firstFile);
        assertEquals("getFile should return the name set via setFile", firstFile, appender.getFile());

        // Change the file name and verify the update is reflected
        String secondFile = "second.log";
        appender.setFile(secondFile);
        assertEquals("getFile should reflect the most recent setFile call", secondFile, appender.getFile());

        // Setting the file name to null should reset the internal state
        appender.setFile(null);
        assertNull("File name should be null after setting null", appender.getFile());
    }
}
