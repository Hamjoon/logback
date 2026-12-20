package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SBTest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (type parameter can be Object because we are not logging anything)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the raw file property should be null
        assertNull("rawFileProperty should be null before a file is set", appender.rawFileProperty());

        // Set a raw file name that contains a property placeholder – the method must return it unchanged
        String rawPath = "${HOME}/logs/app.log";
        appender.setFile(rawPath);

        // Verify that rawFileProperty returns exactly the string we supplied
        assertEquals("rawFileProperty must return the raw file name that was set", rawPath, appender.rawFileProperty());

        // Changing the file name again should be reflected in rawFileProperty
        String anotherPath = "/var/tmp/another.log";
        appender.setFile(anotherPath);
        assertEquals("rawFileProperty must reflect the most recent file name set", anotherPath, appender.rawFileProperty());
    }
}
