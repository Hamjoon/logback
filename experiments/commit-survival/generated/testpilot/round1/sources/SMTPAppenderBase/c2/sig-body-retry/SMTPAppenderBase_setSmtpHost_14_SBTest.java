package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setSmtpHost(String)}.
 */
public class SMTPAppenderBase_setSmtpHost_14_SBTest {

    @Test
    public void testSetSmtpHost() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            // The abstract method that SMTPAppenderBase requires.
            // For the purpose of this test we can simply return null because
            // the layout is not used by the setSmtpHost logic.
            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                return null;
            }
        };

        // Verify default value is null
        Field hostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        hostField.setAccessible(true);
        assertNull("smtpHost should be null before setting", hostField.get(appender));

        // Set a non‑null host and verify the field is updated
        String expectedHost = "mail.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost should be set to the provided value",
                expectedHost, hostField.get(appender));

        // Set null and verify the field becomes null again
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", hostField.get(appender));
    }
}
