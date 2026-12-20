package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String getSubject() {
            return "Test Subject";
        }

        @Override
        protected String getFrom() {
            return "from@example.com";
        }

        @Override
        protected String[] getTo() {
            return new String[] { "to@example.com" };
        }

        @Override
        protected String[] getCc() {
            return null;
        }

        @Override
        protected String[] getBcc() {
            return null;
        }

        @Override
        protected EventEvaluator<Object> getEvaluator() {
            return null;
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
