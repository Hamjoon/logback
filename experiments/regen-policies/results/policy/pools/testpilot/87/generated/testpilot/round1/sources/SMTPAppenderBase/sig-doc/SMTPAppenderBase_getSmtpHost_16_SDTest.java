package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * so that we can instantiate it in the test.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public String[] getTo() {
            return new String[0];
        }

        @Override
        public String[] getCc() {
            return new String[0];
        }

        @Override
        public String[] getBcc() {
            return new String[0];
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
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the SMTP host should be null
        assertNull("SMTP host should be null before it is set", appender.getSmtpHost());

        // Set a host and verify the getter returns the same value
        String expectedHost = "smtp.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals("SMTP host getter should return the value set via setter",
                expectedHost, appender.getSmtpHost());
    }
}
