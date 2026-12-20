package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SBTest {

    @Test
    public void testSetSmtpPort() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing purposes
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Provide a simple concrete PatternLayout implementation required by the abstract class
                PatternLayout pl = new PatternLayout();
                pl.setContext(getContext());
                pl.setPattern(pattern);
                pl.start();
                return pl;
            }
        };

        // Verify the default SMTP port (Logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port and verify the setter worked
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should be updated to the value set via setSmtpPort", newPort, appender.getSmtpPort());
    }
}
