package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SMTPAppenderBase#setSmtpHost(String)}.
 */
public class SMTPAppenderBase_setSmtpHost_14_SDTest {

    @Test
    public void testSetSmtpHost() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            // The abstract method that must be implemented; it is not used in this test,
            // so a simple stub returning null is sufficient.
            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                return null;
            }
        };

        // --------------------------------------------------------------------
        // 1. Normal non‑null host
        // --------------------------------------------------------------------
        String host = "mail.example.com";
        appender.setSmtpHost(host);

        // Use reflection to read the private smtpHost field
        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);
        Object fieldValue = smtpHostField.get(appender);
        assertEquals("The smtpHost field should contain the value set via setSmtpHost()", host, fieldValue);

        // --------------------------------------------------------------------
        // 2. Null host (should be allowed and result in a null field)
        // --------------------------------------------------------------------
        appender.setSmtpHost(null);
        fieldValue = smtpHostField.get(appender);
        assertNull("The smtpHost field should be null after setting a null value", fieldValue);
    }
}
