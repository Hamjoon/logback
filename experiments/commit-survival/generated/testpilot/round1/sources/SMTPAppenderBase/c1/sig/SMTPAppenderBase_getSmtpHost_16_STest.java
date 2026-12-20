package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_STest {

    @Test
    public void testGetSmtpHost() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        TestAppender appender = new TestAppender();

        // Verify the default SMTP host (as defined in CoreConstants)
        assertEquals(CoreConstants.DEFAULT_SMTP_HOST, appender.getSmtpHost());

        // Change the host and verify the getter reflects the new value
        String customHost = "mail.example.com";
        appender.setSmtpHost(customHost);
        assertEquals(customHost, appender.getSmtpHost());
    }

    // Minimal concrete subclass needed for testing the protected functionality
    private static class TestAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable for the test
        }
    }
}
