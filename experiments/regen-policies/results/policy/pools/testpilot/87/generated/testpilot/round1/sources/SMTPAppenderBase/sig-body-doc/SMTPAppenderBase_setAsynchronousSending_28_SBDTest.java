package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link SMTPAppenderBase#setAsynchronousSending(boolean)}.
 */
public class SMTPAppenderBase_setAsynchronousSending_28_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setAsynchronousSending} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }
    }

    @Test
    public void testSetAsynchronousSending() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the appender sends asynchronously
        assertThat("Default asynchronousSending should be true", appender.isAsynchronousSending(), is(true));

        // Switch to synchronous sending
        appender.setAsynchronousSending(false);
        assertThat("After setting to false, asynchronousSending should be false", appender.isAsynchronousSending(), is(false));

        // Switch back to asynchronous sending
        appender.setAsynchronousSending(true);
        assertThat("After setting to true again, asynchronousSending should be true", appender.isAsynchronousSending(), is(true));
    }
}
