package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#getSmtpPort()}.
 */
public class SMTPAppenderBase_getSmtpPort_20_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that the
     * real constructor is executed and the default field values are set.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            return null; // not needed for this test
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null; // not needed for this test
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null; // not needed for this test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – not used in this test
        }
    }

    @Test
    public void testGetSmtpPort() {
        // instantiate the concrete subclass – the constructor of SMTPAppenderBase
        // will initialise the default SMTP port (25)
        TestAppender appender = new TestAppender();

        // Verify the default SMTP port (as defined in SMTPAppenderBase) is 25.
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port using the public setter and verify the getter reflects the change.
        int newPort = 2525;
        appender.setSmtpPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort()", newPort, appender.getSmtpPort());
    }
}
