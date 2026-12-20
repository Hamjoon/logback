package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_STest {

    @Test
    public void testIsWithJansi() {
        // Create a ConsoleAppender instance (generic type is irrelevant for this test)
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // 1. Default state – withJansi flag is false, so isWithJansi() must be false
        assertFalse("Default withJansi should be false", appender.isWithJansi());

        // 2. Explicitly disable the flag – still false
        appender.setWithJansi(false);
        assertFalse("Explicitly disabling withJansi should be false", appender.isWithJansi());

        // 3. Enable the flag – result depends on whether Jansi is actually available on the classpath
        appender.setWithJansi(true);
        boolean expected = Loader.isJansiPresent();   // corrected method name
        assertEquals("isWithJansi() should reflect Jansi availability when flag is true",
                     expected, appender.isWithJansi());
    }
}
