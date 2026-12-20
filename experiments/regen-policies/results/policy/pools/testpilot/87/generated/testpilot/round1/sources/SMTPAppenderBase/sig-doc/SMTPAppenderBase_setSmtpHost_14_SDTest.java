package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpHost_14_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke the {@code setSmtpHost} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "dummy-subject";
        }

        @Override
        public String getFrom() {
            return "dummy-from@example.com";
        }

        @Override
        public String getTo() {
            return "dummy-to@example.com";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing the actual appending behaviour.
        }
    }

    @Test
    public void testSetSmtpHost() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Access the private field that stores the host name.
        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);

        // Initially the host should be null.
        assertNull("smtpHost should be null before any setter call", smtpHostField.get(appender));

        // Set a non‑null host and verify the field is updated.
        String host = "smtp.example.com";
        appender.setSmtpHost(host);
        assertEquals("smtpHost should be set to the provided value", host, smtpHostField.get(appender));

        // Setting the host to null should clear the field.
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", smtpHostField.get(appender));
    }
}
