package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isAsynchronousSending_27_SBTest {

    /**
     * Verify that {@link SMTPAppenderBase#isAsynchronousSending()} reflects the value
     * set via {@link SMTPAppenderBase#setAsynchronousSending(boolean)} and that the
     * default value is {@code false}.
     */
    @Test
    public void testIsAsynchronousSending() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing purposes.
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // No‑op for testing purposes – returning null is acceptable for this test.
                return null;
            }

            @Override
            public void start() {
                // No‑op; we don't need full start‑up logic for this test.
            }

            @Override
            public void stop() {
                // No‑op.
            }
        };

        // By default the flag should be false.
        assertFalse("asynchronousSending should be false by default",
                appender.isAsynchronousSending());

        // Enable asynchronous sending and verify the getter reflects the change.
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setting to true",
                appender.isAsynchronousSending());

        // Disable again and verify.
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setting to false",
                appender.isAsynchronousSending());
    }
}
