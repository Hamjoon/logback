package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that
     * exposes the protected {@code smtpPort} field via a public getter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be concrete for instantiation.
        }

        public int getSmtpPort() {
            return this.smtpPort;
        }
    }

    @Test
    public void testSetSmtpPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default port (Logback defaults to 25)
        assertEquals(25, appender.getSmtpPort());

        // Change the port and verify the setter updates the field.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals(newPort, appender.getSmtpPort());

        // Another arbitrary value to ensure repeated calls work.
        int anotherPort = 2525;
        appender.setSmtpPort(anotherPort);
        assertEquals(anotherPort, appender.getSmtpPort());
    }
}
