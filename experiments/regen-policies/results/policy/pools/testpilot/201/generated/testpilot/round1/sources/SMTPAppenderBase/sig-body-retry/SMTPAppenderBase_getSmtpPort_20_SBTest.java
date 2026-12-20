package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpPort_20_SBTest {

    @Test
    public void testGetSmtpPort() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // no‑op for testing; returning null is acceptable for this test
                return null;
            }
        };

        // Verify the default SMTP port (Logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port and verify the getter reflects the new value
        appender.setSmtpPort(587);
        assertEquals("SMTP port should reflect the value set via setSmtpPort", 587, appender.getSmtpPort());
    }
}
