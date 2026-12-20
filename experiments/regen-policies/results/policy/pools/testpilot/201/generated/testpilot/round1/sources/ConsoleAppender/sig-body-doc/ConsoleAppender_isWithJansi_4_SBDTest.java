package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_SBDTest {

    @Test
    public void testIsWithJansi() {
        // Create a ConsoleAppender instance (generic type is not relevant for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the withJansi flag should be false
        assertFalse("Default withJansi should be false", appender.isWithJansi());

        // Enable JANSI and verify the flag is true
        appender.setWithJansi(true);
        assertTrue("withJansi should be true after setWithJansi(true)", appender.isWithJansi());

        // Disable JANSI again and verify the flag returns to false
        appender.setWithJansi(false);
        assertFalse("withJansi should be false after setWithJansi(false)", appender.isWithJansi());
    }
}
