package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setFile_1_SBDTest {

    @Test
    public void testSetFile() {
        // Create a FileAppender instance (raw type to avoid generic boilerplate)
        FileAppender<Object> appender = new FileAppender<>();

        // 1. Passing null should result in a null file name
        appender.setFile(null);
        assertNull("File name should be null when setFile(null) is called", appender.getFile());

        // 2. Leading/trailing spaces must be trimmed
        String pathWithSpaces = "   /tmp/logback-test.log   ";
        appender.setFile(pathWithSpaces);
        assertEquals("File name should be trimmed of surrounding whitespace",
                "/tmp/logback-test.log", appender.getFile());

        // 3. A string that contains only whitespace should become an empty string
        appender.setFile("   ");
        assertEquals("File name should be empty after trimming whitespace-only string",
                "", appender.getFile());
    }
}
