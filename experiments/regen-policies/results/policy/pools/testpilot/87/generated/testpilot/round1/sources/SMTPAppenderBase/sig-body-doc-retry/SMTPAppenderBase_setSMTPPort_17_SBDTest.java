package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SMTPAppenderBase#setSMTPPort(int)}.
 */
public class SMTPAppenderBase_setSMTPPort_17_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSMTPPort} method.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null;
        }

        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            // No‑op for the test
        }
    }

    @Test
    public void testSetSMTPPort() {
        MinimalSMTPAppender appender = new MinimalSMTPAppender();

        // Default SMTP port defined by Logback is 25; verify the default first.
        int defaultPort = appender.getSMTPPort();
        assertEquals(25, defaultPort);

        // Change the port using the public alias method.
        int newPort = 587;
        appender.setSMTPPort(newPort);

        // Verify that the internal field was updated via the public getter.
        assertEquals(newPort, appender.getSMTPPort());
    }
}
