package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SBTest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (generic type can be Object for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // Before any file is set, rawFileProperty should return null
        assertNull("rawFileProperty should be null when no file is configured", appender.rawFileProperty());

        // Define a test file name (use a path that does not need to exist for this getter test)
        String testFileName = "target/testRawFileProperty.log";

        // Set the file name on the appender
        appender.setFile(testFileName);

        // rawFileProperty should now return exactly the string that was set
        assertEquals("rawFileProperty should return the file name set via setFile",
                testFileName, appender.rawFileProperty());
    }
}
