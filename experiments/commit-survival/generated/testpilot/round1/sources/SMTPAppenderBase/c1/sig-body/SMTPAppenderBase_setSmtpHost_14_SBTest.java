package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_SBTest {

    /**
     * Verify that {@link SMTPAppenderBase#setSmtpHost(String)} correctly stores the supplied host
     * in the protected {@code smtpHost} field. The test uses an anonymous concrete subclass of the
     * abstract {@code SMTPAppenderBase} so that we can instantiate it directly.
     */
    @Test
    public void testSetSmtpHost() {
        // Create a concrete instance of the abstract class
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for this test
            }

            @Override
            public void start() {
                // No‑op for this test
            }

            @Override
            public void stop() {
                // No‑op for this test
            }
        };

        // 1. Normal host name
        String host1 = "mail.example.com";
        appender.setSmtpHost(host1);
        assertEquals("smtpHost should be set to the provided value", host1, appender.smtpHost);

        // 2. Empty string (allowed by the setter)
        String host2 = "";
        appender.setSmtpHost(host2);
        assertEquals("smtpHost should accept empty strings", host2, appender.smtpHost);

        // 3. Null value – the setter does not guard against null, so the field should become null
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", appender.smtpHost);
    }
}
