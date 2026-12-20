package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_SDTest {

    @Test
    public void testIsWithJansi() {
        // By default the appender should not use JANSI
        ConsoleAppender<Object> defaultAppender = new ConsoleAppender<>();
        assertFalse("Default withJansi should be false", defaultAppender.isWithJansi());

        // Force the appender to try to use JANSI.
        // In the typical test environment the JANSI library is NOT on the classpath,
        // so the internal check should disable it and return false.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setWithJansi(true);
        boolean result = appender.isWithJansi();

        // The method should have detected the missing JANSI library,
        // turned the flag off and returned false.
        assertFalse("isWithJansi() should return false when JANSI is not present", result);
    }
}
