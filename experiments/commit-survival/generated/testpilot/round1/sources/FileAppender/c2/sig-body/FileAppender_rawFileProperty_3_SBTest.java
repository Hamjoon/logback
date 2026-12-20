package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SBTest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (generic type is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the file name is not set, so rawFileProperty should return null
        assertNull("rawFileProperty should be null before a file is set", appender.rawFileProperty());

        // Set a file name and verify rawFileProperty reflects it
        String firstPath = "target/test.log";
        appender.setFile(firstPath);
        assertEquals("rawFileProperty should return the file name that was set", firstPath, appender.rawFileProperty());

        // Change the file name and verify the change is reflected
        String secondPath = "target/another.log";
        appender.setFile(secondPath);
        assertEquals("rawFileProperty should update when the file name changes", secondPath, appender.rawFileProperty());
    }
}
