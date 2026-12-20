package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSSL_33_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code isSSL()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String getSubject() {
            return "test-subject";
        }

        @Override
        protected String getFrom() {
            return "from@example.com";
        }

        @Override
        protected String getTo() {
            return "to@example.com";
        }

        @Override
        protected String getSMTPHost() {
            return "localhost";
        }

        @Override
        protected int getSMTPPort() {
            return 25;
        }
    }

    @Test
    public void testIsSSL() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SSL flag should be false.
        assertFalse("SSL should be disabled by default", appender.isSSL());

        // Enable SSL and verify the getter reflects the change.
        appender.setSSL(true);
        assertTrue("SSL should be enabled after setSSL(true)", appender.isSSL());

        // Disable SSL again and verify.
        appender.setSSL(false);
        assertFalse("SSL should be disabled after setSSL(false)", appender.isSSL());
    }
}
