package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setLocalhost(String)}.
 */
public class SMTPAppenderBase_setLocalhost_22_SDTest {

    @Test
    public void testSetLocalhost() throws Exception {
        // Preserve the original system property so we can restore it after the test.
        final String propName = "mail.smtp.localhost";
        String original = System.getProperty(propName);
        try {
            // Ensure a clean start.
            System.clearProperty(propName);

            // Create a concrete instance of the abstract SMTPAppenderBase.
            SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op for testing
                }

                @Override
                protected PatternLayout makeNewToPatternLayout(String pattern) {
                    PatternLayout pl = new PatternLayout();
                    pl.setPattern(pattern);
                    pl.setContext(getContext());
                    pl.start();
                    return pl;
                }
            };

            // ---- Test setting a non‑null localhost value ----
            String testHost = "myhost.example.com";
            appender.setLocalhost(testHost);

            // Verify the system property was set.
            assertEquals("System property should be set to the supplied hostname",
                    testHost, System.getProperty(propName));

            // Verify the private field 'localhost' was updated.
            Field localhostField = SMTPAppenderBase.class.getDeclaredField("localhost");
            localhostField.setAccessible(true);
            assertEquals("Appender's localhost field should match the supplied value",
                    testHost, localhostField.get(appender));

            // ---- Test clearing the localhost value (null) ----
            appender.setLocalhost(null);

            // System property should be cleared.
            assertNull("System property should be cleared when null is supplied",
                    System.getProperty(propName));

            // Private field should also be null.
            assertNull("Appender's localhost field should be null after clearing",
                    localhostField.get(appender));

        } finally {
            // Restore the original property value to avoid side effects for other tests.
            if (original != null) {
                System.setProperty(propName, original);
            } else {
                System.clearProperty(propName);
            }
        }
    }
}
