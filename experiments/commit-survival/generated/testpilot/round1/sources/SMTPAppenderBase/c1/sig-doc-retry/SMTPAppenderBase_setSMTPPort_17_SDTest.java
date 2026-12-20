package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPPort_17_SDTest {

    @Test
    public void testSetSMTPPort() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Provide a simple PatternLayout implementation required by the abstract method.
                PatternLayout<Object> pl = new PatternLayout<>();
                pl.setPattern(pattern);
                return pl;
            }
        };

        // Access the private/protected smtpPort field via reflection
        java.lang.reflect.Field portField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        portField.setAccessible(true);

        // Verify the default SMTP port (Logback defaults to 25)
        int defaultPort = portField.getInt(appender);
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Set a new SMTP port and verify the change
        int newPort = 587;
        appender.setSMTPPort(newPort);
        int actualPort = portField.getInt(appender);
        assertEquals("SMTP port should be updated to the value passed to setSMTPPort", newPort, actualPort);
    }
}
