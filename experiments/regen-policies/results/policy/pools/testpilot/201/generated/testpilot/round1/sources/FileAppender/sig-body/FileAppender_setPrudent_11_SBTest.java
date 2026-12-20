package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setPrudent_11_SBTest {

    @Test
    public void testSetPrudent() {
        // Create a FileAppender instance (generic type can be Object)
        FileAppender<Object> appender = new FileAppender<>();

        // By default the prudent flag should be false
        assertFalse("Prudent should be false by default", appender.isPrudent());

        // Enable prudent mode and verify the flag is set
        appender.setPrudent(true);
        assertTrue("Prudent should be true after setPrudent(true)", appender.isPrudent());

        // Disable prudent mode again and verify the flag is cleared
        appender.setPrudent(false);
        assertFalse("Prudent should be false after setPrudent(false)", appender.isPrudent());
    }
}
