package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSTARTTLS_32_STest {

    @Test
    public void testSetSTARTTLS() {
        // Use the concrete implementation provided by logback‑classic
        SMTPAppender appender = new SMTPAppender();

        // By default the STARTTLS flag should be false
        assertFalse("STARTTLS should be disabled by default", appender.isSTARTTLS());

        // Enable STARTTLS and verify the change is reflected
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be enabled after setSTARTTLS(true)", appender.isSTARTTLS());

        // Disable STARTTLS again and verify
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be disabled after setSTARTTLS(false)", appender.isSTARTTLS());
    }
}
