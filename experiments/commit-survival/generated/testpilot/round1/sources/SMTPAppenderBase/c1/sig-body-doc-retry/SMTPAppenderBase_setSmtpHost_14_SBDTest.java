package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * exercise the {@code setSmtpHost} method. The abstract {@code sendBuffer},
     * {@code append} and {@code makeNewToPatternLayout} methods are implemented as
     * no‑ops because the test does not involve any actual e‑mail sending or layout
     * processing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        protected void sendBuffer(CyclicBufferTracker<Object> cb) {
            // no‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // no‑op layout for testing; returning null is acceptable here
            return null;
        }
    }

    @Test
    public void testSetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify default is null
        assertNull("smtpHost should be null before being set", appender.getSmtpHost());

        // Set a normal host name and verify
        String host = "mail.example.com";
        appender.setSmtpHost(host);
        assertEquals("smtpHost should be set to the provided value", host, appender.getSmtpHost());

        // Set to another value
        String anotherHost = "smtp.another.org";
        appender.setSmtpHost(anotherHost);
        assertEquals("smtpHost should be updated to the new value", anotherHost, appender.getSmtpHost());

        // Setting null should clear the field
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", appender.getSmtpHost());
    }
}
