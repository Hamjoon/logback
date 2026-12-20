package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setAsynchronousSending} method.
     * The class uses raw types to avoid the need for Logback‑classic on the
     * test classpath.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase {

        @Override
        public Layout getLayout() {
            return null; // not needed for this test
        }

        @Override
        public Layout getSubjectLayout() {
            return null; // not needed for this test
        }

        @Override
        protected Layout makeNewToPatternLayout(String pattern) {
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
    public void testSetAsynchronousSending() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default Logback's SMTPAppenderBase sends asynchronously.
        assertTrue("Default should be asynchronous", appender.isAsynchronousSending());

        // Switch to synchronous sending.
        appender.setAsynchronousSending(false);
        assertFalse("After setting to false it should be synchronous", appender.isAsynchronousSending());

        // Switch back to asynchronous sending.
        appender.setAsynchronousSending(true);
        assertTrue("After setting to true it should be asynchronous again", appender.isAsynchronousSending());
    }
}
