package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSTARTTLS_32_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        // The abstract method that SMTPAppenderBase requires.
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Return a simple PatternLayout; the pattern is irrelevant for this test.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            return layout;
        }
    }

    @Test
    public void testSetSTARTTLS() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default STARTTLS should be disabled (false)
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // Enable STARTTLS and verify the flag is set
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting to true", appender.isSTARTTLS());

        // Disable STARTTLS again and verify the flag is cleared
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after setting to false", appender.isSTARTTLS());
    }
}
