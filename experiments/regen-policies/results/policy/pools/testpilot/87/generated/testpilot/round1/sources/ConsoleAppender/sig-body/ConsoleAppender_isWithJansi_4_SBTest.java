package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_SBTest {

    @Test
    public void testIsWithJansi() {
        // Create a ConsoleAppender instance (raw type to avoid dealing with generics)
        ConsoleAppender appender = new ConsoleAppender();

        // By default the withJansi flag should be false
        assertFalse("withJansi should be false by default", appender.isWithJansi());

        // Enable Jansi and verify the flag changes to true
        appender.setWithJansi(true);
        assertTrue("withJansi should be true after setWithJansi(true)", appender.isWithJansi());

        // Disable Jansi again and verify the flag returns to false
        appender.setWithJansi(false);
        assertFalse("withJansi should be false after setWithJansi(false)", appender.isWithJansi());
    }
}
