package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SBTest {

    @Test
    public void testRawFileProperty() {
        // 1. When no file is set, rawFileProperty should return null.
        FileAppender<Object> appenderNoFile = new FileAppender<>();
        assertNull("rawFileProperty should be null when no file is configured", appenderNoFile.rawFileProperty());

        // 2. After setting a concrete file name, rawFileProperty must return the exact string.
        FileAppender<Object> appenderConcrete = new FileAppender<>();
        String concretePath = "logs/app.log";
        appenderConcrete.setFile(concretePath);
        assertEquals("rawFileProperty should return the concrete file name that was set",
                concretePath, appenderConcrete.rawFileProperty());

        // 3. When the file name contains an unresolved placeholder, rawFileProperty must return it unchanged.
        FileAppender<Object> appenderPlaceholder = new FileAppender<>();
        String placeholderPath = "${HOME}/app.log";
        appenderPlaceholder.setFile(placeholderPath);
        assertEquals("rawFileProperty should return the raw (unresolved) file name",
                placeholderPath, appenderPlaceholder.rawFileProperty());
    }
}
