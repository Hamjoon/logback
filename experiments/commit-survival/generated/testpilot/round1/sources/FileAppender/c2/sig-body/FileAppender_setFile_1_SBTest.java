package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setFile_1_SBTest {

    @Test
    public void testSetFile() {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // 1. Passing null should store null as the file name
        appender.setFile(null);
        assertNull("File name should be null when setFile(null) is called", appender.getFile());

        // 2. Passing a string with leading/trailing spaces should be trimmed
        String spacedPath = "   /tmp/log-with-spaces.log   ";
        appender.setFile(spacedPath);
        assertEquals("File name should be trimmed of surrounding whitespace",
                "/tmp/log-with-spaces.log", appender.getFile());

        // 3. Passing a normal string without spaces should be stored unchanged
        String normalPath = "/var/log/app.log";
        appender.setFile(normalPath);
        assertEquals("File name should remain unchanged when no surrounding whitespace",
                normalPath, appender.getFile());
    }
}
