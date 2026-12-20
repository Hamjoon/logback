package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setFile_1_SBDTest {

    @Test
    public void testSetFile() {
        // Create a raw‑type FileAppender (the generic type is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // 1. Passing null should store a null file name
        appender.setFile(null);
        assertNull("File name should be null when setFile(null) is called", appender.getFile());

        // 2. Passing a string with leading/trailing spaces should be trimmed
        String rawPath = "   target/test-output/logging-test.log   ";
        String expectedPath = rawPath.trim();
        appender.setFile(rawPath);
        assertEquals("File name should be trimmed of surrounding whitespace",
                expectedPath, appender.getFile());

        // 3. Passing a string without surrounding spaces should be stored unchanged
        String cleanPath = "target/test-output/clean.log";
        appender.setFile(cleanPath);
        assertEquals("File name should be stored unchanged when no surrounding whitespace",
                cleanPath, appender.getFile());
    }
}
