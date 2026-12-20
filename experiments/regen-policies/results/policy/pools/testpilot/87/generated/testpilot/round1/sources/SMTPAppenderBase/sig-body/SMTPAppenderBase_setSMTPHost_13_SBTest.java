package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_SBTest {

    @Test
    public void testSetSMTPHost() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the object to exist for the test
            }
        };

        // --------------------------------------------------------------------
        // 1. Verify that a normal (non‑null) host value is stored correctly.
        // --------------------------------------------------------------------
        String expectedHost = "mail.example.com";
        appender.setSMTPHost(expectedHost);

        // Try to read the value via a public getter if it exists; otherwise,
        // fall back to reflective access of the private field.
        String actualHost;
        try {
            // Some Logback versions expose a getter named getSMTPHost()
            actualHost = (String) SMTPAppenderBase.class
                    .getMethod("getSMTPHost")
                    .invoke(appender);
        } catch (NoSuchMethodException nsme) {
            // No getter – access the private field directly.
            java.lang.reflect.Field field = SMTPAppenderBase.class
                    .getDeclaredField("smtpHost");
            field.setAccessible(true);
            actualHost = (String) field.get(appender);
        }
        assertEquals("SMTP host should be stored exactly as supplied", expectedHost, actualHost);

        // --------------------------------------------------------------------
        // 2. Verify that passing null clears the stored host.
        // --------------------------------------------------------------------
        appender.setSMTPHost(null);

        try {
            actualHost = (String) SMTPAppenderBase.class
                    .getMethod("getSMTPHost")
                    .invoke(appender);
        } catch (NoSuchMethodException nsme) {
            java.lang.reflect.Field field = SMTPAppenderBase.class
                    .getDeclaredField("smtpHost");
            field.setAccessible(true);
            actualHost = (String) field.get(appender);
        }
        assertNull("SMTP host should be null after setting null", actualHost);
    }
}
