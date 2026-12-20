package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isPrudent_10_SBTest {

    @Test
    public void testIsPrudent() {
        // Create a FileAppender instance (generic type can be Object for testing)
        FileAppender<Object> appender = new FileAppender<>();

        // By default, the prudent flag should be false
        assertFalse("Prudent should be false by default", appender.isPrudent());

        // Set the prudent flag to true and verify
        appender.setPrudent(true);
        assertTrue("Prudent should be true after setting to true", appender.isPrudent());

        // Reset the prudent flag to false and verify again
        appender.setPrudent(false);
        assertFalse("Prudent should be false after setting back to false", appender.isPrudent());
    }
}
