package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.util.JansiUtil;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_STest {

    @Test
    public void testIsWithJansi() throws Exception {
        // Prepare a ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Access the private static field that caches Jansi availability
        Field jansiCacheField = JansiUtil.class.getDeclaredField("JANSI_PRESENT");
        jansiCacheField.setAccessible(true);

        // -------------------------------------------------
        // Scenario 1: Jansi is reported as available
        // -------------------------------------------------
        jansiCacheField.set(null, Boolean.TRUE); // simulate Jansi on classpath
        appender.setWithJansi(true);
        assertTrue("When Jansi is available and withJansi is true, isWithJansi() should return true",
                appender.isWithJansi());

        appender.setWithJansi(false);
        assertFalse("When withJansi is false, isWithJansi() must return false even if Jansi is present",
                appender.isWithJansi());

        // -------------------------------------------------
        // Scenario 2: Jansi is reported as NOT available
        // -------------------------------------------------
        jansiCacheField.set(null, Boolean.FALSE); // simulate Jansi missing
        appender.setWithJansi(true);
        assertFalse("When Jansi is not available, isWithJansi() must return false regardless of the flag",
                appender.isWithJansi());

        appender.setWithJansi(false);
        assertFalse("When withJansi is false and Jansi is missing, isWithJansi() must still return false",
                appender.isWithJansi());
    }
}
