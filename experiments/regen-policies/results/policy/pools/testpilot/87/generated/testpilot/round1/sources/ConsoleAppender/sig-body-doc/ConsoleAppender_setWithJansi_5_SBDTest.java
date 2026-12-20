package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConsoleAppender_setWithJansi_5_SBDTest {

    @Test
    public void testSetWithJansi() throws Exception {
        // Create a fresh ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Access the private 'withJansi' field via reflection
        Field withJansiField = ConsoleAppender.class.getDeclaredField("withJansi");
        withJansiField.setAccessible(true);

        // Verify the default value is false
        assertFalse("Default withJansi should be false", (Boolean) withJansiField.get(appender));

        // Set the flag to true and verify the internal state changes accordingly
        appender.setWithJansi(true);
        assertTrue("withJansi should be true after setWithJansi(true)", (Boolean) withJansiField.get(appender));

        // Set the flag back to false and verify again
        appender.setWithJansi(false);
        assertFalse("withJansi should be false after setWithJansi(false)", (Boolean) withJansiField.get(appender));
    }
}
