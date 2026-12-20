package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setFile_1_SBTest {

    @Test
    public void testSetFile() {
        // Create a FileAppender instance (generic type can be Object)
        FileAppender<Object> appender = new FileAppender<>();

        // 1. Passing null should store a null file name
        appender.setFile(null);
        assertNull("File name should be null when setFile(null) is called", appender.getFile());

        // 2. Passing a string with surrounding whitespace should be trimmed
        String rawName = "   logs/app.log   ";
        appender.setFile(rawName);
        assertEquals("File name should be trimmed of leading/trailing spaces",
                rawName.trim(), appender.getFile());

        // 3. Passing a clean string (no surrounding whitespace) should be stored unchanged
        String cleanName = "logs/clean.log";
        appender.setFile(cleanName);
        assertEquals("File name should remain unchanged when no surrounding spaces are present",
                cleanName, appender.getFile());
    }
}
