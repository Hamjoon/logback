package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSmtpPort(int)}.
 */
public class SMTPAppenderBase_setSmtpPort_18_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSmtpPort} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }
    }

    @Test
    public void testSetSmtpPort() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Use reflection to access the protected smtpPort field defined in SMTPAppenderBase
        Field portField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        portField.setAccessible(true);

        // Verify the default value (as documented) is 25
        int defaultPort = (int) portField.get(appender);
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Set a new port value
        int newPort = 587;
        appender.setSmtpPort(newPort);

        // Verify that the field was updated
        int actualPort = (int) portField.get(appender);
        assertEquals("SMTP port should be updated to the value passed to setSmtpPort", newPort, actualPort);
    }
}
