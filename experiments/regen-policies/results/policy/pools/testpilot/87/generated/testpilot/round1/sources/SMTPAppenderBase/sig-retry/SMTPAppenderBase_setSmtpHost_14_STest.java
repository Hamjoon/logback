package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_STest {

    // Minimal concrete subclass of SMTPAppenderBase to allow instantiation.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing purposes.
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }

        // The abstract methods required by SMTPAppenderBase.
        @Override
        protected PatternLayoutBase<Object> makeSubjectLayout() {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return null.
            return null;
        }
    }

    @Test
    public void testSetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify that a normal host name is stored correctly.
        String host = "smtp.example.org";
        appender.setSmtpHost(host);
        assertEquals("The smtpHost should be set to the provided value", host, appender.getSmtpHost());

        // Verify that setting the host to null clears the stored value.
        appender.setSmtpHost(null);
        assertNull("The smtpHost should be null after setting a null value", appender.getSmtpHost());
    }
}
