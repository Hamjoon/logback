package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setPrudent_11_STest {

    @Test
    public void testSetPrudent() {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Initial state: not prudent and append flag is false
        appender.setAppend(false);
        assertFalse("Appender should not be prudent initially", appender.isPrudent());
        assertFalse("Appender should not be in append mode initially", appender.isAppend());

        // Enable prudent mode – this should also force append mode to true
        appender.setPrudent(true);
        assertTrue("Appender should be prudent after setPrudent(true)", appender.isPrudent());
        assertTrue("Prudent mode must force append mode to true", appender.isAppend());

        // Disable prudent mode – the prudent flag should be cleared,
        // but the append flag should stay unchanged (still true)
        appender.setPrudent(false);
        assertFalse("Appender should not be prudent after setPrudent(false)", appender.isPrudent());
        assertTrue("Append flag should remain true after disabling prudent mode", appender.isAppend());
    }
}
