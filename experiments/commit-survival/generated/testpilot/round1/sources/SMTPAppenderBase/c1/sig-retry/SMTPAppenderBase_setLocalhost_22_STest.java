package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setLocalhost_22_STest {

    /**
     * Concrete subclass exposing the protected {@code localhost} field via a getter.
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
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        /** expose the protected field for verification */
        public String getLocalhost() {
            return this.localhost;
        }
    }

    @Test
    public void testSetLocalhost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the field should contain Logback's default hostname constant.
        assertEquals(CoreConstants.DEFAULT_HOSTNAME, appender.getLocalhost());

        // Set a non‑null hostname and verify it is stored.
        String customHost = "mail.example.com";
        appender.setLocalhost(customHost);
        assertEquals(customHost, appender.getLocalhost());

        // Setting the hostname to null should result in a null field value.
        appender.setLocalhost(null);
        assertNull(appender.getLocalhost());
    }
}
