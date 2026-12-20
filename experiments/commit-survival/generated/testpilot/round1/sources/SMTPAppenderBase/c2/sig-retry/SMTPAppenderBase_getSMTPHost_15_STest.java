package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testGetSMTPHost() {
        // Create an instance without configuring the host
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default value (Logback returns null if not set; some versions fall back to "localhost")
        String defaultHost = appender.getSMTPHost();
        assertTrue("Default SMTP host should be null or \"localhost\"",
                defaultHost == null || "localhost".equals(defaultHost));

        // Configure a custom SMTP host and verify the getter returns the same value
        String customHost = "mail.example.com";
        appender.setSMTPHost(customHost);
        assertEquals("Getter should return the value set via setter", customHost, appender.getSMTPHost());
    }
}
