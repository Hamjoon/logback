package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_isPrudent_10_SDTest {

    @Test
    public void testIsPrudent() {
        // Create a FileAppender instance (raw type to avoid generic boilerplate)
        FileAppender<?> appender = new FileAppender<>();

        // By default the prudent flag should be false
        assertFalse("Prudent mode should be disabled by default", appender.isPrudent());

        // Enable prudent mode and verify the flag changes
        appender.setPrudent(true);
        assertTrue("Prudent mode should be enabled after setPrudent(true)", appender.isPrudent());

        // Disable prudent mode again and verify
        appender.setPrudent(false);
        assertFalse("Prudent mode should be disabled after setPrudent(false)", appender.isPrudent());
    }
}
