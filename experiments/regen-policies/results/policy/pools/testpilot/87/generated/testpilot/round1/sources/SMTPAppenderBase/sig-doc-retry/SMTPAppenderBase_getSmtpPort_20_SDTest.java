package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpPort_20_SDTest {

    /**
     * Concrete subclass of {@link SMTPAppenderBase} to allow instantiation.
     * The generic type is {@link Object} because the abstract methods do not
     * depend on the event type for this test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object event) {
            return null;
        }

        @Override
        protected String makeBody(Object event) {
            return null;
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            return layout;
        }
    }

    @Test
    public void testGetSmtpPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (as defined in SMTPAppenderBase) is 25
        assertEquals("Default SMTP port should be 25", 25, appender.getSmtpPort());

        // Change the port using the public setter and verify the getter reflects it
        int customPort = 587;
        appender.setSmtpPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSmtpPort()", customPort,
                appender.getSmtpPort());
    }
}
