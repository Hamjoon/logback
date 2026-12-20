package ch.qos.logback.core;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_getFile_4_SDTest {

    @Test
    public void testGetFile() {
        // Create a FileAppender instance (generic type required for compilation)
        FileAppender<ILoggingEvent> appender = new FileAppender<>();

        // Initially the file property should be null
        assertNull("File should be null before it is set", appender.getFile());

        // Set a file name and verify that getFile() returns the same value
        String expectedFile = "target/testGetFile.log";
        appender.setFile(expectedFile);
        assertEquals("getFile() should return the file name that was set", expectedFile, appender.getFile());
    }
}
