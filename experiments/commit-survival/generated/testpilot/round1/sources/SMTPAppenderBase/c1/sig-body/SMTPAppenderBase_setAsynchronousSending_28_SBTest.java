package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setAsynchronousSending(boolean)}.
 */
public class SMTPAppenderBase_setAsynchronousSending_28_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and inspect the protected {@code asynchronousSending} field.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        protected void start() {
            // no‑op
        }

        @Override
        protected void stop() {
            // no‑op
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // no‑op
        }
    }

    @Test
    public void testSetAsynchronousSending() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access the protected field via reflection.
        Field asyncField = SMTPAppenderBase.class.getDeclaredField("asynchronousSending");
        asyncField.setAccessible(true);

        // Default value should be false.
        assertFalse("Default asynchronousSending should be false", (Boolean) asyncField.get(appender));

        // Set to true and verify.
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setting true", (Boolean) asyncField.get(appender));

        // Set back to false and verify.
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setting false", (Boolean) asyncField.get(appender));
    }
}
