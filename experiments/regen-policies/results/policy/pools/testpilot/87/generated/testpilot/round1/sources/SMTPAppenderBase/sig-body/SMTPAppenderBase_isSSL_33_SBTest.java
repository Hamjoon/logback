package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSSL_33_SBTest {

    @Test
    public void testIsSSL() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // By default the ssl flag should be false
        assertFalse("SSL should be false by default", appender.isSSL());

        // Enable SSL and verify
        appender.setSSL(true);
        assertTrue("SSL should be true after setSSL(true)", appender.isSSL());

        // Disable SSL again and verify
        appender.setSSL(false);
        assertFalse("SSL should be false after setSSL(false)", appender.isSSL());
    }
}
