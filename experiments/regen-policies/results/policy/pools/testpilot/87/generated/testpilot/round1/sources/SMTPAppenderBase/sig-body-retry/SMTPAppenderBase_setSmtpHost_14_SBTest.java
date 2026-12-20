package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and test the {@code setSmtpHost}/{@code getSmtpHost} methods.
     * All abstract methods are implemented with no‑op or {@code null} returns,
     * because they are irrelevant for this particular test.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object event) {
            return null;
        }

        @Override
        protected void makeBody(Object event, StringBuilder sb) {
            // no‑op
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }
    }

    @Test
    public void testSetSmtpHost() {
        // Create a concrete instance of the dummy appender
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify the default value is null (as defined in the base class)
        assertNull("Default smtpHost should be null", appender.getSmtpHost());

        // Set a new SMTP host and verify it is stored correctly
        String expectedHost = "mail.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost should be set to the value provided",
                expectedHost, appender.getSmtpHost());

        // Change the host to another value and verify again
        String anotherHost = "smtp.another.org";
        appender.setSmtpHost(anotherHost);
        assertEquals("smtpHost should reflect the most recent value set",
                anotherHost, appender.getSmtpHost());

        // Setting the host to null should reset the field to null
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", appender.getSmtpHost());
    }
}
