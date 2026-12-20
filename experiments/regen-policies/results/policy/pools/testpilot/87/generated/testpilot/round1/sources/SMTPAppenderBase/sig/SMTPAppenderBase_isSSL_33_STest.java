package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSSL_33_STest {

    @Test
    public void testIsSSL() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String getSubject(Object eventObject) {
                // Not needed for this test
                return null;
            }
        };

        // By default the SSL flag should be false
        assertFalse("SSL should be disabled by default", appender.isSSL());

        // Enable SSL and verify the flag changes
        appender.setSSL(true);
        assertTrue("SSL should be enabled after setSSL(true)", appender.isSSL());

        // Disable SSL again and verify
        appender.setSSL(false);
        assertFalse("SSL should be disabled after setSSL(false)", appender.isSSL());
    }
}
