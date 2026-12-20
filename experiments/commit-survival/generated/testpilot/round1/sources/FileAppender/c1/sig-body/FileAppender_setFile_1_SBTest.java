package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setFile_1_SBTest {

    @Test
    public void testSetFile() {
        // Create a FileAppender instance (generic type can be Object)
        FileAppender<Object> appender = new FileAppender<>();

        // 1. Passing null should store null as the file name
        appender.setFile(null);
        assertNull("File name should be null when setFile(null) is called", appender.getFile());

        // 2. Passing a string with leading/trailing spaces should be trimmed
        String pathWithSpaces = "  /tmp/log.txt  ";
        appender.setFile(pathWithSpaces);
        assertEquals("File name should be trimmed of surrounding spaces",
                "/tmp/log.txt", appender.getFile());

        // 3. Passing a string that consists only of spaces should become an empty string after trimming
        appender.setFile("   ");
        assertEquals("File name consisting only of spaces should be trimmed to empty string",
                "", appender.getFile());
    }
}
