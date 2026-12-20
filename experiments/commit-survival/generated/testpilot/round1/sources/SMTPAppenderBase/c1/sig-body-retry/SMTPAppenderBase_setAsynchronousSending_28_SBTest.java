package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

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
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // no‑op
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            // the context is required for the layout to work correctly
            pl.setContext(getContext());
            pl.start();
            return pl;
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
