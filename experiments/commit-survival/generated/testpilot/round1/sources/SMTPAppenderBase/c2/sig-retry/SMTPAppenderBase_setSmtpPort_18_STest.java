package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        // Required abstract methods from SMTPAppenderBase
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return null
            return null;
        }

        @Override
        protected Layout<Object> makeNewSubjectPatternLayout(String pattern) {
            // Not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testSetSmtpPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (as defined in SMTPAppenderBase) is 25
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port and verify the setter updates the internal state
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should be updated to the value set via setSmtpPort", newPort, appender.getSmtpPort());
    }
}
