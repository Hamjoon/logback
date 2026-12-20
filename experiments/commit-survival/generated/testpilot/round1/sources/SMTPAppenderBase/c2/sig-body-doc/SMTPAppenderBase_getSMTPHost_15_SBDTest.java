package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and test the {@code getSMTPHost()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the host handling logic.
        }
    }

    @Test
    public void testGetSMTPHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SMTP host should be {@code null}.
        assertNull("Default SMTP host should be null", appender.getSMTPHost());

        // After setting a host, the getter must return the same value.
        String expectedHost = "smtp.example.org";
        appender.setSMTPHost(expectedHost);
        assertEquals("Getter should return the host that was set", expectedHost, appender.getSMTPHost());
    }
}
