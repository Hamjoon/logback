package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpPort_20_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the object to be instantiable for the test.
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Simple implementation sufficient for the test – create a PatternLayout,
            // set the pattern, start it and return.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.start();
            return layout;
        }
    }

    @Test
    public void testGetSmtpPort() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify the default SMTP port (as defined in SMTPAppenderBase) is 25
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port and verify the getter reflects the new value
        int customPort = 587;
        appender.setSmtpPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort", customPort, appender.getSmtpPort());
    }
}
