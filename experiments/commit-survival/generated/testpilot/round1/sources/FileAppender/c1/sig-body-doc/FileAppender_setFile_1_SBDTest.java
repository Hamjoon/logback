package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class FileAppender_setFile_1_SBDTest {

    @Test
    public void testSetFile() throws Exception {
        // create a concrete instance of FileAppender (generic type Object is sufficient)
        FileAppender<Object> appender = new FileAppender<>();

        // --------------------------------------------------------------------
        // 1. Passing null should store a null reference in the internal field.
        // --------------------------------------------------------------------
        appender.setFile(null);
        Field fileNameField = FileAppender.class.getDeclaredField("fileName");
        fileNameField.setAccessible(true);
        assertNull("fileName should be null after setFile(null)", fileNameField.get(appender));

        // --------------------------------------------------------------------
        // 2. Passing a non‑null string with surrounding whitespace must be trimmed.
        // --------------------------------------------------------------------
        String rawPath = "   /tmp/logback-test.log   ";
        appender.setFile(rawPath);
        String storedPath = (String) fileNameField.get(appender);
        assertEquals("fileName should be trimmed of leading/trailing spaces",
                "/tmp/logback-test.log", storedPath);

        // --------------------------------------------------------------------
        // 3. Passing a string that is only whitespace should result in an empty string.
        // --------------------------------------------------------------------
        appender.setFile("   \t  ");
        String emptyPath = (String) fileNameField.get(appender);
        assertEquals("fileName should be an empty string after trimming whitespace-only input",
                "", emptyPath);
    }
}
