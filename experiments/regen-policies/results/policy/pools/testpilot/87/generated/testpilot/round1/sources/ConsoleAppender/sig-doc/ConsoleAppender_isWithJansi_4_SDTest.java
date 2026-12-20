package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_SDTest {

    @Test
    public void testIsWithJansi() {
        // Create a ConsoleAppender instance (raw type to avoid generic boilerplate)
        ConsoleAppender appender = new ConsoleAppender();

        // By default the withJansi flag should be false
        assertFalse("Default withJansi should be false", appender.isWithJansi());

        // Enable JANSI and verify the flag changes to true
        appender.setWithJansi(true);
        assertTrue("withJansi should be true after setting it to true", appender.isWithJansi());

        // Disable JANSI again and verify the flag returns to false
        appender.setWithJansi(false);
        assertFalse("withJansi should be false after setting it to false", appender.isWithJansi());
    }
}
