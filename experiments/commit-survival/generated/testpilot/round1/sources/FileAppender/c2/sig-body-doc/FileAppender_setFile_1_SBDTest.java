package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setFile_1_SBDTest {

    @Test
    public void testSetFile() {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // 1. Passing null should result in a null file name
        appender.setFile(null);
        assertNull("File name should be null when setFile(null) is called", appender.getFile());

        // 2. Passing a string with surrounding whitespace should be trimmed
        String rawPath = "   /tmp/logback-test.log   ";
        String expectedPath = "/tmp/logback-test.log";
        appender.setFile(rawPath);
        assertEquals("File name should be trimmed of leading/trailing whitespace",
                expectedPath, appender.getFile());
    }
}
