package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_STest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // 1. Verify that rawFileProperty returns exactly the value set via setFile,
        //    without performing any variable substitution.
        String rawPath = "${HOME}/logs/app.log";
        appender.setFile(rawPath);
        assertEquals("rawFileProperty should return the exact string set via setFile",
                     rawPath, appender.rawFileProperty());

        // 2. Verify behaviour when the file property is cleared (set to null).
        appender.setFile(null);
        assertNull("rawFileProperty should return null when the file property is null",
                   appender.rawFileProperty());
    }
}
