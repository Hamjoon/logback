package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setLocalhost_22_SDTest {

    /**
     * Verifies that {@link SMTPAppenderBase#setLocalhost(String)} correctly
     * updates the system property {@code mail.smtp.localhost} and the
     * internal {@code localhost} field. The test also checks that passing
     * {@code null} clears the property and the field.
     */
    @Test
    public void testSetLocalhost() {
        // Preserve any existing value so we do not disturb the environment.
        String original = System.getProperty("mail.smtp.localhost");
        try {
            // Ensure a clean start.
            System.clearProperty("mail.smtp.localhost");

            // Use a minimal concrete subclass of the abstract SMTPAppenderBase.
            TestSMTPAppender appender = new TestSMTPAppender();

            // -----------------------------------------------------------------
            // 1. Set a non‑null localhost value and verify both the system
            //    property and the appender's getter reflect the new value.
            // -----------------------------------------------------------------
            String host = "myhost.example.com";
            appender.setLocalhost(host);
            assertEquals("System property should be set to the provided host",
                    host, System.getProperty("mail.smtp.localhost"));
            assertEquals("Appender's localhost field should be set",
                    host, appender.getLocalhost());

            // -----------------------------------------------------------------
            // 2. Set the localhost to null and verify that the property is
            //    cleared and the getter returns null.
            // -----------------------------------------------------------------
            appender.setLocalhost(null);
            assertNull("System property should be cleared when null is passed",
                    System.getProperty("mail.smtp.localhost"));
            assertNull("Appender's localhost field should be cleared",
                    appender.getLocalhost());

        } finally {
            // Restore the original property value (or clear it) to avoid side‑effects.
            if (original != null) {
                System.setProperty("mail.smtp.localhost", original);
            } else {
                System.clearProperty("mail.smtp.localhost");
            }
        }
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required
     * for testing the {@code setLocalhost} method. All abstract methods are
     * stubbed out because they are irrelevant for this particular test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: not needed for this test.
        }

        /**
         * {@link SMTPAppenderBase} requires subclasses to provide a concrete
         * {@code Layout} implementation for pattern conversion. For the purpose
         * of this test we return a very simple layout that just returns the
         * supplied pattern (ignoring the actual event).
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    // The layout is irrelevant for the test; return the pattern.
                    return pattern;
                }
            };
        }
    }
}
