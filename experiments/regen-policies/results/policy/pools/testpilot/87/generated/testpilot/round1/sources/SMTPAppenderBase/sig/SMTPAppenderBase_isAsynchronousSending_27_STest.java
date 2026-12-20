package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isAsynchronousSending_27_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code isAsynchronousSending()} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing actual logging behaviour.
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op: sending is irrelevant for this test.
        }
    }

    @Test
    public void testIsAsynchronousSending() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default Logback's SMTPAppenderBase enables asynchronous sending.
        assertTrue("Asynchronous sending should be enabled by default",
                appender.isAsynchronousSending());

        // Disable asynchronous sending via the public setter.
        appender.setAsynchronousSending(false);
        assertFalse("Asynchronous sending should be disabled after setter call",
                appender.isAsynchronousSending());

        // Re‑enable it and verify again.
        appender.setAsynchronousSending(true);
        assertTrue("Asynchronous sending should be re‑enabled after setter call",
                appender.isAsynchronousSending());
    }
}
