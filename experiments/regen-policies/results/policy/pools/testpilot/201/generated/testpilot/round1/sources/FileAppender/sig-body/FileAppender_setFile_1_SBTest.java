package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setFile_1_SBTest {

    @Test
    public void testSetFile() {
        // Create a FileAppender instance (generic type is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // 1. Passing null should store a null fileName
        appender.setFile(null);
        assertNull("fileName should be null when setFile(null) is called", appender.fileName);

        // 2. Passing a normal file name without surrounding spaces should be stored unchanged
        String normalName = "log.txt";
        appender.setFile(normalName);
        assertEquals("fileName should be unchanged when no surrounding spaces", normalName, appender.fileName);

        // 3. Passing a file name with leading/trailing spaces should be trimmed
        String spacedName = "   /tmp/app.log   ";
        appender.setFile(spacedName);
        assertEquals("fileName should be trimmed of surrounding spaces", "/tmp/app.log", appender.fileName);

        // 4. Passing a string that consists only of spaces should become an empty string after trimming
        String onlySpaces = "    ";
        appender.setFile(onlySpaces);
        assertEquals("fileName should be empty string after trimming only spaces", "", appender.fileName);
    }
}
