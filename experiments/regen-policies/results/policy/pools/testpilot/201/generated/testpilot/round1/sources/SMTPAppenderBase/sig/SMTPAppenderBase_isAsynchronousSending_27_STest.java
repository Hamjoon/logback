package ch.qos.logback.core.net;

import ch.qos.logback.core.CyclicBuffer;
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
