package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SBDTest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (generic type is not relevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Before any file is set, rawFileProperty should return null
        assertNull("rawFileProperty should be null before a file is configured", appender.rawFileProperty());

        // Define a test file path
        String testFilePath = "target/test-logs/sample.log";

        // Configure the appender with the test file path
        appender.setFile(testFilePath);

        // After setting the file, rawFileProperty should return the exact value supplied
        assertEquals("rawFileProperty should return the configured file name",
                     testFilePath, appender.rawFileProperty());
    }
}
