package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setAsynchronousSending(boolean)}.
 */
public class SMTPAppenderBase_setAsynchronousSending_28_SDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setAsynchronousSending} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null; // not needed for this test
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null; // not needed for this test
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    @Test
    public void testSetAsynchronousSending() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // The default value in Logback is true (asynchronous sending enabled)
        Field asyncField = SMTPAppenderBase.class.getDeclaredField("asynchronousSending");
        asyncField.setAccessible(true);
        assertTrue("Default should be asynchronous", (Boolean) asyncField.get(appender));

        // Switch to synchronous sending
        appender.setAsynchronousSending(false);
        assertFalse("After setting to false it should be synchronous", (Boolean) asyncField.get(appender));

        // Switch back to asynchronous sending
        appender.setAsynchronousSending(true);
        assertTrue("After setting to true it should be asynchronous again", (Boolean) asyncField.get(appender));
    }
}
