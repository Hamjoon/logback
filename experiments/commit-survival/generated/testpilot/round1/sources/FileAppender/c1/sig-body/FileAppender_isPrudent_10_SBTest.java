package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isPrudent_10_SBTest {

    @Test
    public void testIsPrudent() {
        // Create a FileAppender instance (type parameter can be any Object)
        FileAppender<Object> appender = new FileAppender<>();

        // By default, prudent mode should be false
        assertFalse("Prudent should be false by default", appender.isPrudent());

        // Enable prudent mode and verify
        appender.setPrudent(true);
        assertTrue("Prudent should be true after setPrudent(true)", appender.isPrudent());

        // Disable prudent mode again and verify
        appender.setPrudent(false);
        assertFalse("Prudent should be false after setPrudent(false)", appender.isPrudent());
    }
}
