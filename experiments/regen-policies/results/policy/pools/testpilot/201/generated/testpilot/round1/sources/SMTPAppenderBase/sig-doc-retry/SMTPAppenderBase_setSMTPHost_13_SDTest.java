package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link SMTPAppenderBase#setSMTPHost(String)}.
 *
 * The original test used {@code ch.qos.logback.classic.net.SMTPAppender},
 * which is not available in the current classpath.  To keep the test
 * self‑contained we create a minimal concrete subclass of {@code SMTPAppenderBase}
 * that implements the required abstract {@code append} method.
 */
public class SMTPAppenderBase_setSMTPHost_13_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}
     * used only for exercising the {@code setSMTPHost} / {@code getSMTPHost}
     * methods.
     */
    private static class TestAppender extends SMTPAppenderBase {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually log anything.
        }
    }

    @Test
    public void testSetSMTPHost() {
        // Create a concrete SMTPAppender (which extends SMTPAppenderBase)
        TestAppender appender = new TestAppender();

        // Initially the host should be null
        assertNull("SMTP host should be null before being set", appender.getSMTPHost());

        // Set a valid host and verify the getter returns the same value
        String host = "smtp.example.com";
        appender.setSMTPHost(host);
        assertEquals("SMTP host should be set to the provided value", host, appender.getSMTPHost());

        // Setting the host to null should clear the value
        appender.setSMTPHost(null);
        assertNull("SMTP host should be null after being cleared", appender.getSMTPHost());
    }
}
