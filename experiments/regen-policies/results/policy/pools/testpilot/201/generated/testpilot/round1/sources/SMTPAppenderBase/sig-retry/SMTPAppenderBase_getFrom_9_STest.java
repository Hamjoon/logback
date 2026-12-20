package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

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

            // -----------------------------------------------------------------
            // 1. When no explicit "from" address is set, getFrom() should build
            //    a default address from the system properties.
            // -----------------------------------------------------------------
            // Use a tiny concrete subclass of the abstract class – no mocking needed.
            SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op – not needed for this test
                }

                @Override
                public String getSubject(Object eventObject) {
                    // no‑op – not needed for this test
                    return null;
                }
            };

            // Ensure the internal field is null before any setter call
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
     * via reflection. This is only used to verify the initial state of the appender.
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
