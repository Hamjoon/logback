package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SDTest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance with a concrete type argument
        FileAppender<Object> appender = new FileAppender<>();

        // By default the raw file property should be null
        assertNull("rawFileProperty() should return null before a file is set", appender.rawFileProperty());

        // Set a file name and verify that rawFileProperty() returns the exact value supplied
        String expectedFile = "target/test-output.log";
        appender.setFile(expectedFile);
        assertEquals("rawFileProperty() should return the file name that was set", expectedFile, appender.rawFileProperty());

        // Change the file name to another value and verify again
        String anotherFile = "target/another.log";
        appender.setFile(anotherFile);
        assertEquals("rawFileProperty() should reflect the most recent file name", anotherFile, appender.rawFileProperty());
    }
}
