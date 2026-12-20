package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ConsoleAppender_setWithJansi_5_SBTest {

    @Test
    public void testSetWithJansi() throws Exception {
        // Create a fresh ConsoleAppender instance
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Use reflection to access the private 'withJansi' field
        Field withJansiField = ConsoleAppender.class.getDeclaredField("withJansi");
        withJansiField.setAccessible(true);

        // Default value should be false (as per Logback's source)
        assertFalse("Initial withJansi should be false", (boolean) withJansiField.get(appender));

        // Set to true and verify
        appender.setWithJansi(true);
        assertTrue("withJansi should be true after setWithJansi(true)", (boolean) withJansiField.get(appender));

        // Set back to false and verify again
        appender.setWithJansi(false);
        assertFalse("withJansi should be false after setWithJansi(false)", (boolean) withJansiField.get(appender));
    }
}
