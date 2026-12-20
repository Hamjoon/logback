package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setPrudent_11_SBDTest {

    @Test
    public void testSetPrudent() {
        // Create a FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Verify the default configuration before any change
        assertFalse("Prudent should be false by default", appender.isPrudent());
        assertTrue("Append should be true by default", appender.isAppend());
        assertFalse("BufferedIO should be false by default", appender.isBufferedIO());
        assertTrue("ImmediateFlush should be true by default", appender.isImmediateFlush());

        // Enable prudent mode
        appender.setPrudent(true);

        // In prudent mode Logback forces a specific configuration:
        // - prudent flag becomes true
        // - append is forced to false
        // - bufferedIO is forced to false
        // - immediateFlush is forced to true
        assertTrue("Prudent should be true after setPrudent(true)", appender.isPrudent());
        assertFalse("Append must be false in prudent mode", appender.isAppend());
        assertFalse("BufferedIO must be false in prudent mode", appender.isBufferedIO());
        assertTrue("ImmediateFlush must be true in prudent mode", appender.isImmediateFlush());

        // Disable prudent mode again
        appender.setPrudent(false);

        // The prudent flag should be cleared; other flags are *not* automatically restored,
        // they retain the values forced by the previous call (this matches Logback's behaviour).
        assertFalse("Prudent should be false after setPrudent(false)", appender.isPrudent());
        // The following assertions document the expected state after disabling prudent.
        // They are not strictly required for the core test but help ensure no side‑effects.
        assertFalse("Append remains false after disabling prudent", appender.isAppend());
        assertFalse("BufferedIO remains false after disabling prudent", appender.isBufferedIO());
        assertTrue("ImmediateFlush remains true after disabling prudent", appender.isImmediateFlush());
    }
}
