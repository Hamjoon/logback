package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_SDTest {

    @Test
    public void testIsWithJansi() throws Exception {
        // By default the appender should not use JANSI
        ConsoleAppender<Object> defaultAppender = new ConsoleAppender<>();
        assertFalse("Default withJansi should be false", defaultAppender.isWithJansi());

        // Simulate an environment where the JANSI library is NOT available.
        // The ConsoleAppender checks a static flag in JansiSupport; we force that flag to false.
        disableJansiSupport();

        // Now force the appender to try to use JANSI.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setWithJansi(true);
        boolean result = appender.isWithJansi();

        // The method should have detected the missing JANSI library,
        // turned the flag off and returned false.
        assertFalse("isWithJansi() should return false when JANSI is not present", result);
    }

    /**
     * Forces the internal JansiSupport flag that indicates the presence of the JANSI library
     * to {@code false}. This makes the test deterministic regardless of the actual classpath.
     */
    private static void disableJansiSupport() throws Exception {
        try {
            // The class that holds the JANSI‑availability flag.
            Class<?> jansiSupportClass = Class.forName("ch.qos.logback.core.jansi.JansiSupport");

            // Set every static boolean field in that class to false.
            // In the current Logback implementation there is a single field (e.g. JANSI_PRESENT),
            // but iterating makes the code robust against future changes.
            for (Field field : jansiSupportClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == boolean.class) {
                    field.setAccessible(true);
                    field.setBoolean(null, false);
                }
            }
        } catch (ClassNotFoundException ignored) {
            // If the JansiSupport class does not exist, the environment already behaves as if JANSI is missing.
        }
    }
}
