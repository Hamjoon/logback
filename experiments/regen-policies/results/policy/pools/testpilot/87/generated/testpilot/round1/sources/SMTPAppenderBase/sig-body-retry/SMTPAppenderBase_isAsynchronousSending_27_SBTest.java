package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#isAsynchronousSending()}.
 */
public class SMTPAppenderBase_isAsynchronousSending_27_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     * The abstract layout methods are stubbed with {@code null} because they are not
     * exercised by the {@code isAsynchronousSending()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test; return null.
            return null;
        }
    }

    @Test
    public void testIsAsynchronousSending() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the flag should be false.
        assertFalse("Default asynchronousSending should be false", appender.isAsynchronousSending());

        // Enable asynchronous sending and verify the getter reflects the change.
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setter", appender.isAsynchronousSending());

        // Disable again and verify.
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after resetting", appender.isAsynchronousSending());
    }
}
