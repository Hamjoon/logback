package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.Layout;

/**
 * Test for {@link SMTPAppenderBase#setAsynchronousSending(boolean)}.
 * Uses a minimal concrete subclass of {@link SMTPAppenderBase} to avoid
 * depending on the {@code logback-classic} module.
 */
public class SMTPAppenderBase_setAsynchronousSending_28_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}
     * required for testing the asynchronous‑sending flag.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public String getBody() {
            return "test-body";
        }

        @Override
        public Layout<Object> getLayout() {
            // No layout needed for this test.
            return null;
        }
    }

    @Test
    public void testSetAsynchronousSending() {
        // Use the concrete MinimalSMTPAppender (subclass of SMTPAppenderBase) to exercise the method.
        MinimalSMTPAppender appender = new MinimalSMTPAppender();

        // By default the appender sends mail asynchronously.
        assertTrue("Default asynchronousSending should be true", appender.isAsynchronousSending());

        // Switch to synchronous sending and verify the flag changes.
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setting to false", appender.isAsynchronousSending());

        // Switch back to asynchronous sending and verify again.
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setting to true", appender.isAsynchronousSending());
    }
}
