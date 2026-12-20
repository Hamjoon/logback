package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_STest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (generic type can be Object for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Before any file is set, rawFileProperty should be null
        assertNull("rawFileProperty should be null before a file is set", appender.rawFileProperty());

        // Define a test file path
        String testPath = "logs/test.log";

        // Set the file property
        appender.setFile(testPath);

        // rawFileProperty must return exactly the string that was set
        assertEquals("rawFileProperty should return the raw file string that was set",
                testPath, appender.rawFileProperty());

        // Change the file property to another value and verify again
        String anotherPath = "/var/tmp/another.log";
        appender.setFile(anotherPath);
        assertEquals("rawFileProperty should reflect the new raw file string",
                anotherPath, appender.rawFileProperty());
    }
}
