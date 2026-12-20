package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SDTest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Initially the raw file property should be null
        assertNull("rawFileProperty should be null before a file is set", appender.rawFileProperty());

        // Set a concrete file name and verify that rawFileProperty returns the exact value supplied
        String fileName = "logs/test.log";
        appender.setFile(fileName);
        assertEquals("rawFileProperty should return the exact file name that was set",
                     fileName, appender.rawFileProperty());

        // Change the file name to a different value (including a placeholder) and verify again
        String placeholderFile = "${HOME}/app.log";
        appender.setFile(placeholderFile);
        assertEquals("rawFileProperty should return the raw (un‑expanded) file property",
                     placeholderFile, appender.rawFileProperty());
    }
}
