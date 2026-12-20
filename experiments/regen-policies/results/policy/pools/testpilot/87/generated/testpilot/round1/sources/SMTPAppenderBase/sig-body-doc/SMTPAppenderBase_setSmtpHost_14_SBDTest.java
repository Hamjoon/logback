package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and verify the behaviour of {@code setSmtpHost(String)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // Simple implementations of the abstract methods required by SMTPAppenderBase.
        @Override
        protected String getSubject(Object event) {
            return "test-subject";
        }

        @Override
        protected String getBody(Object event) {
            return "test-body";
        }

        // Expose the protected smtpHost field for verification.
        String getSmtpHost() {
            return this.smtpHost;
        }
    }

    @Test
    public void testSetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify default is null before any configuration.
        assertNull("smtpHost should be null before being set", appender.getSmtpHost());

        // Set a host name and verify that the setter stores the value correctly.
        String expectedHost = "smtp.example.org";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost should be set to the value passed to setSmtpHost",
                     expectedHost, appender.getSmtpHost());

        // Setting a different host should overwrite the previous value.
        String newHost = "mail.another.com";
        appender.setSmtpHost(newHost);
        assertEquals("smtpHost should be updated when setSmtpHost is called again",
                     newHost, appender.getSmtpHost());

        // Setting null should clear the host (the implementation simply assigns the value).
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", appender.getSmtpHost());
    }
}
