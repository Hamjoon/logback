package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setLocalhost_22_SBDTest {

    @Test
    public void testSetLocalhost() {
        // Preserve original system property to avoid side‑effects
        String original = System.getProperty("mail.smtp.localhost");
        try {
            // Create a minimal concrete instance of the abstract class
            SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
                @Override
                protected void append(Object eventObject) {
                    // no‑op
                }

                @Override
                public void start() {
                    // no‑op
                }

                @Override
                public void stop() {
                    // no‑op
                }

                // The abstract method that the test previously missed.
                @Override
                protected ch.qos.logback.core.LayoutBase<Object> makeNewToPatternLayout(String pattern) {
                    // For the purpose of this test a simple stub returning null is sufficient.
                    return null;
                }
            };

            // Invoke the method under test
            String expectedHost = "my.test.host";
            appender.setLocalhost(expectedHost);

            // Verify that the protected field was updated
            assertEquals("The localhost field should be set to the supplied value",
                    expectedHost, appender.localhost);

            // Verify that the corresponding system property was also set
            assertEquals("The system property mail.smtp.localhost should reflect the supplied value",
                    expectedHost, System.getProperty("mail.smtp.localhost"));
        } finally {
            // Restore original system property state
            if (original != null) {
                System.setProperty("mail.smtp.localhost", original);
            } else {
                System.clearProperty("mail.smtp.localhost");
            }
        }
    }
}
