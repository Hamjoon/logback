package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSmtpHost} method.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected String makeSubject(Object eventObject) {
            return "test-subject";
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Simple stub layout that returns an empty string.
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }
            };
        }
    }

    @Test
    public void testSetSmtpHost() {
        TestAppender appender = new TestAppender();

        // Initially the smtpHost field should be null
        assertNull("smtpHost should be null before any setter call", appender.getSmtpHost());

        // Set a normal host name and verify the field is updated
        String firstHost = "mail.example.com";
        appender.setSmtpHost(firstHost);
        assertEquals("smtpHost should be set to the first value", firstHost, appender.getSmtpHost());

        // Change to a different host name and verify the update
        String secondHost = "smtp.another.org";
        appender.setSmtpHost(secondHost);
        assertEquals("smtpHost should be updated to the second value", secondHost, appender.getSmtpHost());

        // Setting the host to null should clear the field
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", appender.getSmtpHost());
    }
}
