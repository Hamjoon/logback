package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SBDTest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the raw file property should be null
        assertNull("rawFileProperty should be null before a file is set", appender.rawFileProperty());

        // Set a file name and verify that rawFileProperty returns the exact value
        String expectedFileName = "target/test-logs/appender-test.log";
        appender.setFile(expectedFileName);
        assertEquals("rawFileProperty should return the file name that was set",
                     expectedFileName, appender.rawFileProperty());

        // Change the file name again to ensure the method reflects updates
        String newFileName = "target/test-logs/appender-test-2.log";
        appender.setFile(newFileName);
        assertEquals("rawFileProperty should reflect the most recent file name",
                     newFileName, appender.rawFileProperty());
    }
}
