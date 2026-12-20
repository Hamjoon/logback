package ch.qos.logback.core.net;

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
        protected String getSubject() {
            return null;
        }

        @Override
        protected String getFrom() {
            return null;
        }

        @Override
        protected String[] getTo() {
            return new String[0];
        }

        @Override
        protected String[] getCc() {
            return new String[0];
        }

        @Override
        protected String[] getBcc() {
            return new String[0];
        }

        @Override
        protected EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        protected Layout<Object> getLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we do not need a real layout.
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
