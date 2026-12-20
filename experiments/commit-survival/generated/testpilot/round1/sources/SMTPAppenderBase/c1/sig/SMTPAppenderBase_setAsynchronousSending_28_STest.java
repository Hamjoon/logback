package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<ILoggingEvent> {
        @Override
        protected void append(ILoggingEvent eventObject) {
            // no‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<ILoggingEvent> cb) {
            // no‑op for testing
        }
    }

    @Test
    public void testSetAsynchronousSending() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the flag should be false
        assertFalse("Default asynchronousSending should be false", appender.isAsynchronousSending());

        // Enable asynchronous sending and verify
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setting to true", appender.isAsynchronousSending());

        // Disable again and verify
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setting to false", appender.isAsynchronousSending());
    }
}
