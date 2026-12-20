package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSTARTTLS_31_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String getSubject() {
            return null;
        }

        @Override
        protected Layout<Object> getLayout() {
            return null;
        }

        @Override
        protected EventEvaluator<Object> getEvaluator() {
            return null;
        }

        // No additional behaviour needed for this test
    }

    @Test
    public void testIsSTARTTLS() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the STARTTLS flag should be false
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // Enable STARTTLS and verify the getter reflects the change
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting to true", appender.isSTARTTLS());

        // Disable STARTTLS again and verify
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after setting to false", appender.isSTARTTLS());
    }
}
