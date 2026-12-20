package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SBDTest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (raw type to avoid generic boilerplate)
        FileAppender appender = new FileAppender();

        // Before any file is set, rawFileProperty should return null
        assertNull("rawFileProperty should be null before a file is configured", appender.rawFileProperty());

        // Define a test file name and set it on the appender
        String testFileName = "target/testRawFile.log";
        appender.setFile(testFileName);

        // After setting the file, rawFileProperty must return the exact value supplied
        assertEquals("rawFileProperty should return the file name that was set", testFileName, appender.rawFileProperty());
    }
}
