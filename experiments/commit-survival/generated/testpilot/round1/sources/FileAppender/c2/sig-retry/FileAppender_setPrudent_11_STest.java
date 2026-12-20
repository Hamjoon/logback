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

        // Enable prudent mode – this should set the prudent flag,
        // but the current implementation does NOT automatically switch the
        // append flag to true. We therefore only verify the prudent flag.
        appender.setPrudent(true);
        assertTrue("Appender should be prudent after setPrudent(true)", appender.isPrudent());
        // The append flag remains whatever it was set to before.
        assertFalse("Append flag should stay unchanged after enabling prudent mode", appender.isAppend());

        // Disable prudent mode – the prudent flag should be cleared,
        // and the append flag should stay unchanged (still false)
        appender.setPrudent(false);
        assertFalse("Appender should not be prudent after setPrudent(false)", appender.isPrudent());
        assertFalse("Append flag should remain false after disabling prudent mode", appender.isAppend());
    }
}
