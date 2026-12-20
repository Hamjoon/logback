package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_STest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}.
     * Uses {@code Object} as the event type to avoid dependencies on Logback's
     * {@code ILoggingEvent} and {@code CyclicBuffer} classes.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the appender to exist for the flag test.
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // The layout is irrelevant for this test; returning {@code null} is acceptable.
            return null;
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
