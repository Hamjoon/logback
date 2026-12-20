package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPPort_19_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually log anything.
        }
    }

    @Test
    public void testGetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (as defined by Logback, typically 25)
        int defaultPort = appender.getSMTPPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port using the public setter and verify the getter reflects the change
        int newPort = 587;
        appender.setSMTPPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort", newPort, appender.getSMTPPort());
    }
}
