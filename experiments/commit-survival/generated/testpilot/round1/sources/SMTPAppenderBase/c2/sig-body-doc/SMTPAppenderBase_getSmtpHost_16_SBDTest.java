package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getSmtpHost()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public String getTo() {
            return null;
        }

        @Override
        public String getCc() {
            return null;
        }

        @Override
        public String getBcc() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }
    }

    @Test
    public void testGetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the smtpHost should be null
        assertNull("smtpHost should be null before it is set", appender.getSmtpHost());

        // Set a host and verify the getter returns the same value
        String expectedHost = "smtp.example.org";
        appender.setSmtpHost(expectedHost);
        assertEquals("smtpHost getter should return the value set via setter",
                     expectedHost, appender.getSmtpHost());
    }
}
