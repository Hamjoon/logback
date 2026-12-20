package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that exposes the
     * protected {@code smtpPort} field via a public getter. This allows us to
     * verify that {@code setSmtpPort(int)} correctly updates the internal state.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        public void start() {
            // No‑op – not needed for this test
        }

        @Override
        public void stop() {
            // No‑op – not needed for this test
        }

        /** Expose the protected smtpPort field for assertions. */
        public int getSmtpPort() {
            return this.smtpPort;
        }
    }

    @Test
    public void testSetSmtpPort() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Verify the default port (as defined in SMTPAppenderBase) is 25
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port to a typical submission port and verify the change
        appender.setSmtpPort(587);
        assertEquals("SMTP port should be updated to 587", 587, appender.getSmtpPort());

        // Setting the port to an arbitrary positive value should also be reflected
        appender.setSmtpPort(2525);
        assertEquals("SMTP port should be updated to 2525", 2525, appender.getSmtpPort());

        // Even a non‑standard (including zero) value is accepted – the method
        // does not perform validation, it simply stores the supplied int.
        appender.setSmtpPort(0);
        assertEquals("SMTP port should be updated to 0", 0, appender.getSmtpPort());

        appender.setSmtpPort(-1);
        assertEquals("SMTP port should be updated to -1", -1, appender.getSmtpPort());
    }
}
