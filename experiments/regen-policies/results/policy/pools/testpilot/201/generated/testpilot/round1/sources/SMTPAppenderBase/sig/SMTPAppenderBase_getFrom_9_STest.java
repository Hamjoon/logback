package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getFrom()}.
 */
public class SMTPAppenderBase_getFrom_9_STest {

    @Test
    public void testGetFrom() {
        // Preserve original system properties so we can restore them after the test
        String originalUser = System.getProperty("user.name");
        String originalMailHost = System.getProperty("mail.host");

        try {
            // Define deterministic system properties for the default‑from calculation
            System.setProperty("user.name", "testuser");
            System.setProperty("mail.host", "example.com");

            // Create a real‑method mock of the abstract class.
            // CALLS_REAL_METHODS makes concrete methods (like getFrom, setFrom) execute
            // while abstract methods stay as no‑ops.
            @SuppressWarnings("unchecked")
            SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>)
                    Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

            // -----------------------------------------------------------------
            // 1. When no explicit "from" address is set, getFrom() should build
            //    a default address from the system properties.
            // -----------------------------------------------------------------
            // Ensure the internal field is null (the mock starts with default values)
            assertNull("The internal 'from' field should be null before any setter call",
                    getInternalFromField(appender));

            String expectedDefault = "testuser@example.com";
            assertEquals("Default from address is built from system properties",
                    expectedDefault, appender.getFrom());

            // -----------------------------------------------------------------
            // 2. After an explicit value is supplied via setFrom(...), getFrom()
            //    must return that exact value.
            // -----------------------------------------------------------------
            String customFrom = "custom@domain.org";
            appender.setFrom(customFrom);
            assertEquals("Explicitly set from address must be returned unchanged",
                    customFrom, appender.getFrom());

        } finally {
            // Restore original system properties to avoid side effects on other tests
            restoreProperty("user.name", originalUser);
            restoreProperty("mail.host", originalMailHost);
        }
    }

    /**
     * Helper that reads the private {@code from} field of {@link SMTPAppenderBase}
     * via reflection. This is only used to verify the initial state of the mock.
     */
    private static String getInternalFromField(SMTPAppenderBase<?> appender) {
        try {
            java.lang.reflect.Field f = SMTPAppenderBase.class.getDeclaredField("from");
            f.setAccessible(true);
            return (String) f.get(appender);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Restores a system property to its original value (or clears it if it was null).
     */
    private static void restoreProperty(String key, String originalValue) {
        if (originalValue == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, originalValue);
        }
    }
}
