package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isAsynchronousSending_27_STest {

    @Test
    public void testIsAsynchronousSending() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op implementation for testing purposes.
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // The layout is not needed for this test, so we return null.
                return null;
            }
        };

        // By default the asynchronous flag should be false.
        assertFalse("Default asynchronous sending should be false", appender.isAsynchronousSending());

        // Enable asynchronous sending via the public setter.
        appender.setAsynchronousSending(true);
        assertTrue("Asynchronous sending should be true after setter call", appender.isAsynchronousSending());

        // Disable it again and verify.
        appender.setAsynchronousSending(false);
        assertFalse("Asynchronous sending should be false after resetting", appender.isAsynchronousSending());
    }
}
