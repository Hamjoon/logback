package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }

    @Test
    public void testGetSMTPHost() {
        // 1. Verify default host when none is configured
        TestSMTPAppender defaultAppender = new TestSMTPAppender();
        // The default should be CoreConstants.DEFAULT_SMTP_HOST ("localhost")
        assertEquals(CoreConstants.DEFAULT_SMTP_HOST, defaultAppender.getSMTPHost());

        // 2. Verify that a configured host is returned correctly
        TestSMTPAppender customAppender = new TestSMTPAppender();
        String customHost = "mail.example.com";
        customAppender.setSMTPHost(customHost);
        assertEquals(customHost, customAppender.getSMTPHost());
    }
}
