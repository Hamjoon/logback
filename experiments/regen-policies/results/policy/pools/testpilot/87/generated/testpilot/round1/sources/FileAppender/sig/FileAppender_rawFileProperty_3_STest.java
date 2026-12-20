package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_STest {

    @Test
    public void testRawFileProperty() {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // By default no file has been set – rawFileProperty should be null
        assertNull("rawFileProperty should be null before a file is set", appender.rawFileProperty());

        // Define a file name that contains a property placeholder
        String rawPath = "target/test-logs/${user.name}/app.log";

        // Set the file on the appender
        appender.setFile(rawPath);

        // rawFileProperty must return exactly the string that was supplied,
        // i.e. it must not resolve the placeholder.
        assertEquals("rawFileProperty must return the raw, un‑resolved file string",
                     rawPath, appender.rawFileProperty());

        // Change the system property that appears in the placeholder.
        // This may affect getFile() (which resolves placeholders) but must NOT affect rawFileProperty.
        System.setProperty("user.name", "differentUser");
        assertEquals("rawFileProperty must remain unchanged after external property changes",
                     rawPath, appender.rawFileProperty());
    }
}
