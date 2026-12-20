package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_SDTest {

    @Test
    public void testIsWithJansi() {
        // Create a ConsoleAppender instance (type parameter is irrelevant for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // By default the withJansi flag is false, so isWithJansi() must return false
        assertFalse("Default isWithJansi() should be false", appender.isWithJansi());

        // Enable the withJansi flag
        appender.setWithJansi(true);

        // JANSI library is not on the test classpath, therefore isWithJansi() should still be false
        assertFalse("isWithJansi() should be false when JANSI is not present even if flag is true",
                appender.isWithJansi());

        // Disable the flag again and verify the result stays false
        appender.setWithJansi(false);
        assertFalse("isWithJansi() should remain false after disabling the flag", appender.isWithJansi());
    }
}
