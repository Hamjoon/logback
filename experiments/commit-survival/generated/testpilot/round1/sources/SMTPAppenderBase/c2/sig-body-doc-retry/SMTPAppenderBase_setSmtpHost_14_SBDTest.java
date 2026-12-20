package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_SBDTest {

    @Test
    public void testSetSmtpHost() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public Layout<Object> getSubjectLayout() {
                return null;
            }

            @Override
            public Layout<Object> getBodyLayout() {
                return null;
            }

            @Override
            protected String makeSubject(Object eventObject) {
                return null;
            }

            @Override
            protected String makeBody(Object eventObject) {
                return null;
            }

            // The abstract method introduced in newer versions of Logback
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // For the purpose of this test we can simply return null.
                // In a real implementation this would create a PatternLayout.
                return null;
            }
        };

        // Verify default value is null
        assertNull("smtpHost should be null before being set", appender.getSmtpHost());

        // Set a host name and verify the getter returns the same value
        String expectedHost = "mail.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost should be set to the value passed to setSmtpHost",
                     expectedHost, appender.getSmtpHost());

        // Set another value (including an empty string) to ensure the setter overwrites correctly
        String anotherHost = "";
        appender.setSmtpHost(anotherHost);
        assertEquals("smtpHost should be updated when setSmtpHost is called again",
                     anotherHost, appender.getSmtpHost());

        // Finally, set null and verify the field becomes null again
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", appender.getSmtpHost());
    }
}
