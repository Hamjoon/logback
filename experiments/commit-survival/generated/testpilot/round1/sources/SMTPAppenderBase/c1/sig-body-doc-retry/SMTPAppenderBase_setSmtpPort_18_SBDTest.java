package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSmtpPort} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // -----------------------------------------------------------------
        // Abstract method stubs required by SMTPAppenderBase
        // -----------------------------------------------------------------
        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public CyclicBufferTracker getCyclicBufferTracker() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for the test
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // No‑op for the test – returning null is acceptable for this unit test
            return null;
        }
    }

    @Test
    public void testSetSmtpPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (as defined in SMTPAppenderBase) is 25
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port to a typical alternative (e.g., 587) and verify
        appender.setSmtpPort(587);
        assertEquals("SMTP port should be updated to the value passed to setSmtpPort",
                587, appender.getSmtpPort());

        // Also test setting to zero (edge case) – the setter does not validate
        appender.setSmtpPort(0);
        assertEquals("SMTP port should reflect the value 0 after setting it", 0, appender.getSmtpPort());
    }
}
