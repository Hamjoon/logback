package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_STest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // 1. When a file name is set, rawFileProperty() should return the exact string
        String rawPath = "${HOME}/logs/app.log";
        appender.setFile(rawPath);
        assertEquals("rawFileProperty should return the exact value set via setFile()", 
                     rawPath, appender.rawFileProperty());

        // 2. When the file property is cleared (set to null), rawFileProperty() should return null
        appender.setFile(null);
        assertNull("rawFileProperty should be null after clearing the file property", 
                   appender.rawFileProperty());
    }
}
