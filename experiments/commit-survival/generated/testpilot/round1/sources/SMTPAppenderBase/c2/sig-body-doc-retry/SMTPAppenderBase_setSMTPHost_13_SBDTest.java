package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSMTPHost(String)}.
 */
public class SMTPAppenderBase_setSMTPHost_13_SBDTest {

    @Test
    public void testSetSMTPHost() throws Exception {
        // Create a concrete instance of the abstract class
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
                // For the purpose of this test we can return null – the method is never used.
                return null;
            }
        };

        // 1. Normal (non‑null) host
        String expectedHost = "mail.example.com";
        appender.setSMTPHost(expectedHost);

        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);
        Object actualHost = smtpHostField.get(appender);
        assertEquals("SMTP host should be set to the supplied value", expectedHost, actualHost);

        // 2. Null host – the field should become null
        appender.setSMTPHost(null);
        Object nullHost = smtpHostField.get(appender);
        assertNull("SMTP host should be null after setting a null value", nullHost);
    }
}
