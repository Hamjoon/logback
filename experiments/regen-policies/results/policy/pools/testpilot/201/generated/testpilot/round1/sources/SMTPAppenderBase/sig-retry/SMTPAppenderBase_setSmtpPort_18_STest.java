package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "Test Subject";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String[] getTo() {
            return new String[] { "to@example.com" };
        }

        @Override
        public String[] getCc() {
            return null;
        }

        @Override
        public String[] getBcc() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // The layout must be started before use; start it here to keep the dummy simple.
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetSmtpPort() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify the default SMTP port (Logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port and verify the setter updates the internal state
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should be updated to the value set via setSmtpPort", newPort, appender.getSmtpPort());
    }
}
