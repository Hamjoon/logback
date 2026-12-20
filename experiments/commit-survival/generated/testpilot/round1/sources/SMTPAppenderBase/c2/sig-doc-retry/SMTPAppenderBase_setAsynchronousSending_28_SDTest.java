package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Test for {@link SMTPAppenderBase#setAsynchronousSending(boolean)}.
 */
public class SMTPAppenderBase_setAsynchronousSending_28_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code setAsynchronousSending(boolean)}.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "dummy-subject";
        }

        @Override
        public String getBody() {
            return "dummy-body";
        }

        /**
         * The abstract method required by {@link SMTPAppenderBase}.  For the
         * purpose of this test we can return a simple {@link PatternLayout}
         * that is correctly initialised.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetAsynchronousSending() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the appender sends mail asynchronously.
        assertTrue("Default should be asynchronous", appender.isAsynchronousSending());

        // Switch to synchronous sending and verify the flag changes.
        appender.setAsynchronousSending(false);
        assertFalse("After setting to false it should be synchronous", appender.isAsynchronousSending());

        // Switch back to asynchronous sending and verify again.
        appender.setAsynchronousSending(true);
        assertTrue("After setting to true it should be asynchronous again", appender.isAsynchronousSending());
    }
}
