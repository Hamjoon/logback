package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_STest {

    @Test
    public void testIsWithJansi() {
        // Create a new ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the withJansi flag should be false
        assertFalse("Default withJansi should be false", appender.isWithJansi());

        // Enable Jansi support
        appender.setWithJansi(true);
        assertTrue("withJansi should be true after setting it to true", appender.isWithJansi());

        // Disable Jansi support again
        appender.setWithJansi(false);
        assertFalse("withJansi should be false after setting it back to false", appender.isWithJansi());
    }
}
