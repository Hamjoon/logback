package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

// ch.qos.logback.core.net.SMTPAppenderBase
// public boolean isSSL()
public class SMTPAppenderBase_isSSL_33_STest {

    /**
     * A minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * so that we can instantiate it for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the SSL flag behaviour.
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
