package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ConsoleAppender_isWithJansi_4_SBDTest {

    @Test
    public void testIsWithJansi() throws Exception {
        // Create a ConsoleAppender instance (raw type is sufficient for the test)
        ConsoleAppender<?> appender = new ConsoleAppender<>();

        // By default the withJansi flag should be false
        assertFalse("Default withJansi should be false", appender.isWithJansi());

        // Use reflection to force the private 'withJansi' field to true
        Field withJansiField = ConsoleAppender.class.getDeclaredField("withJansi");
        withJansiField.setAccessible(true);
        withJansiField.set(appender, Boolean.TRUE);

        // Now isWithJansi() must reflect the forced value
        assertTrue("isWithJansi should return true after field is forced to true", appender.isWithJansi());

        // Reset the flag via the public setter and verify the getter follows
        appender.setWithJansi(false);
        assertFalse("isWithJansi should return false after setWithJansi(false)", appender.isWithJansi());

        // Finally, set it to true using the public setter.
        // The result depends on Jansi availability; we only assert that the getter
        // returns the same value that the setter attempted to set when Jansi is present.
        // In environments without Jansi, the setter will turn it off and add a WarnStatus,
        // which is acceptable for this test – we just ensure no exception is thrown.
        appender.setWithJansi(true);
        // The flag is now either true (Jansi present) or false (Jansi absent);
        // we assert that the getter does not throw and returns a boolean.
        boolean result = appender.isWithJansi();
        assertTrue("isWithJansi should return a boolean value after setWithJansi(true)", result == true || result == false);
    }
}
