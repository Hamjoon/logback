package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setSmtpPort(int)}.
 */
public class SMTPAppenderBase_setSmtpPort_18_SBTest {

    @Test
    public void testSetSmtpPort() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the instance to test the setter.
            }
        };

        // Verify the default port (Logback defaults to 25)
        Field portField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        portField.setAccessible(true);
        int defaultPort = (int) portField.get(appender);
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Set a custom port and verify that the field is updated
        int customPort = 2525;
        appender.setSmtpPort(customPort);
        int actualPort = (int) portField.get(appender);
        assertEquals("SMTP port should be updated by setSmtpPort()", customPort, actualPort);
    }
}
