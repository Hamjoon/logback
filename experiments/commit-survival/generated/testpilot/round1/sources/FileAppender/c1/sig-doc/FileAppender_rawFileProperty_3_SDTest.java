package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SDTest {

    @Test
    public void testRawFileProperty() {
        // Create an anonymous concrete instance of the abstract FileAppender
        FileAppender<Object> appender = new FileAppender<Object>() {};

        // Before any file is set, rawFileProperty should be null
        assertNull("rawFileProperty should be null when no file is configured", appender.rawFileProperty());

        // Set a file name and verify that rawFileProperty returns the exact value supplied
        String expectedFile = "target/test-output/sample.log";
        appender.setFile(expectedFile);
        assertEquals("rawFileProperty should return the value set via setFile()", expectedFile, appender.rawFileProperty());

        // Changing the file should be reflected immediately
        String newFile = "target/test-output/another.log";
        appender.setFile(newFile);
        assertEquals("rawFileProperty should reflect the most recent file value", newFile, appender.rawFileProperty());
    }
}
