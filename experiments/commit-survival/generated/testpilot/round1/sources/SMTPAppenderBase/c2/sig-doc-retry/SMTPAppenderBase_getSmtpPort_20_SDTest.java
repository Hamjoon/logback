package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpPort_20_SDTest {

    @Test
    public void testGetSmtpPort() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // This method is not needed for the current test; returning null is sufficient.
                return null;
            }
        };

        // 1. Verify the default SMTP port (logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // 2. Set a valid custom port and verify it is returned
        appender.setSmtpPort(587);
        assertEquals("Custom SMTP port should be 587", 587, appender.getSmtpPort());
    }
}
