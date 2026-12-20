package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setPrudent_11_SBTest {

    @Test
    public void testSetPrudent() {
        // Create a FileAppender instance for a generic type (Object)
        FileAppender<Object> appender = new FileAppender<>();

        // Provide a minimal context – required for the appender lifecycle
        appender.setContext(new ContextBase());

        // By default the prudent flag should be false
        assertFalse("Prudent should be false by default", appender.isPrudent());

        // Enable prudent mode and verify the change
        appender.setPrudent(true);
        assertTrue("Prudent should be true after setPrudent(true)", appender.isPrudent());

        // Disable prudent mode again and verify
        appender.setPrudent(false);
        assertFalse("Prudent should be false after setPrudent(false)", appender.isPrudent());
    }
}
