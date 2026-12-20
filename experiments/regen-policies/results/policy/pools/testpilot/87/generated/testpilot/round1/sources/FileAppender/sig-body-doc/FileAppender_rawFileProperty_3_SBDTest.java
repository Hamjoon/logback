package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SBDTest {

    @Test
    public void testRawFileProperty() {
        // Use a raw type to avoid pulling in a concrete logging event class.
        @SuppressWarnings("rawtypes")
        FileAppender appender = new FileAppender();

        // Before any configuration the raw file property should be null.
        assertNull("rawFileProperty should be null before a file is set", appender.rawFileProperty());

        // Configure the appender with a file name.
        String expectedFile = "target/test-raw-file.log";
        appender.setFile(expectedFile);

        // The rawFileProperty must now return exactly the value we set.
        assertEquals("rawFileProperty should return the file name that was set",
                     expectedFile, appender.rawFileProperty());

        // Changing the file name should be reflected immediately.
        String newFile = "target/another-test-raw-file.log";
        appender.setFile(newFile);
        assertEquals("rawFileProperty should reflect the updated file name",
                     newFile, appender.rawFileProperty());
    }
}
