package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isAppend_2_SBDTest {

    @Test
    public void testIsAppend() {
        // Create a FileAppender instance (raw type is sufficient for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Verify default value (should be true according to Logback's default)
        // If the default changes, the test will still be valid because we explicitly set it next.
        boolean defaultAppend = appender.isAppend();

        // Explicitly set append to true and verify
        appender.setAppend(true);
        assertTrue("Appender should report true after setAppend(true)", appender.isAppend());

        // Explicitly set append to false and verify
        appender.setAppend(false);
        assertFalse("Appender should report false after setAppend(false)", appender.isAppend());

        // Restore the original default (optional, just to demonstrate that the getter reflects the current state)
        appender.setAppend(defaultAppend);
        assertEquals("Appender should reflect the restored default value", defaultAppend, appender.isAppend());
    }
}
