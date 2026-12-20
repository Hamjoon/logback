package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setLocalhost(String)}.
 */
public class SMTPAppenderBase_setLocalhost_22_SDTest {

    /**
     * Verify that {@code setLocalhost} stores the value in the private
     * {@code localhost} field and also sets the system property
     * {@code mail.smtp.localhost}.
     */
    @Test
    public void testSetLocalhost() throws Exception {
        // Preserve any existing value so we can restore it after the test
        String original = System.getProperty("mail.smtp.localhost");

        try {
            // Create a minimal concrete subclass of the abstract base class
            SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
                @Override
                protected String getSubject(Object eventObject) {
                    return null;
                }

                @Override
                protected String getBody(Object eventObject) {
                    return null;
                }

                // The abstract method required by SMTPAppenderBase
                @Override
                protected PatternLayout makeNewToPatternLayout(String pattern) {
                    // Not needed for this test – returning null is sufficient
                    return null;
                }
            };

            // The value we want to set
            String expectedHost = "my.test.host";

            // Invoke the method under test
            appender.setLocalhost(expectedHost);

            // 1. Verify the system property was set
            assertEquals("System property mail.smtp.localhost should be set",
                    expectedHost, System.getProperty("mail.smtp.localhost"));

            // 2. Verify the private field 'localhost' now holds the same value
            Field localhostField = SMTPAppenderBase.class.getDeclaredField("localhost");
            localhostField.setAccessible(true);
            Object fieldValue = localhostField.get(appender);
            assertEquals("Private field 'localhost' should contain the value passed to setLocalhost",
                    expectedHost, fieldValue);
        } finally {
            // Restore the original system property (or clear it if it was not set)
            if (original == null) {
                System.clearProperty("mail.smtp.localhost");
            } else {
                System.setProperty("mail.smtp.localhost", original);
            }
        }
    }
}
