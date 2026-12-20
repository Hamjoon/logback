package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setLocalhost_22_SBTest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public String getSubject(Object event) {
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
        public String getSMTPHost() {
            return null;
        }

        @Override
        public int getSMTPPort() {
            return 0;
        }

        @Override
        public String getSMTPUsername() {
            return null;
        }

        @Override
        public String getSMTPPassword() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        // The abstract start/stop methods are already implemented in AppenderBase,
        // so no further overrides are required for this test.
    }

    @Test
    public void testSetLocalhost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Initially, localhost should be null (default state)
        assertNull("Default localhost should be null", appender.getLocalhost());

        // Set a specific localhost value
        String expectedHost = "mail.example.com";
        appender.setLocalhost(expectedHost);

        // Verify that the value was stored correctly
        assertEquals("Localhost should be set to the provided value", expectedHost, appender.getLocalhost());

        // Setting to null should clear the value
        appender.setLocalhost(null);
        assertNull("Localhost should be null after setting to null", appender.getLocalhost());
    }
}
