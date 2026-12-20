package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SBDTest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * required for instantiation in the test.
     */
    private static class DummyAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test; returning null is acceptable.
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test; returning null is acceptable.
            return null;
        }
    }

    @Test
    public void testGetSMTPHost() {
        DummyAppender appender = new DummyAppender();

        // By default no host is configured.
        assertNull("Default SMTP host should be null", appender.getSMTPHost());

        // Set via the public setter and verify the getter returns the same value.
        String host1 = "smtp.example.com";
        appender.setSMTPHost(host1);
        assertEquals("Getter should return the value set via setSMTPHost", host1, appender.getSMTPHost());

        // Use the alternative setter name (setSmtpHost) and verify the alias getter works.
        String host2 = "mail.example.org";
        appender.setSmtpHost(host2);
        assertEquals("Getter should reflect the value set via setSmtpHost", host2, appender.getSMTPHost());
    }
}
