package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#stop()}.
 *
 * The test creates a minimal concrete subclass of {@link SMTPAppenderBase}
 * (the original class is abstract) and verifies that the {@code started}
 * flag is cleared when {@code stop()} is invoked.
 */
public class SMTPAppenderBase_stop_4_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     * All abstract methods are implemented with no‑op behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // no‑op – we are only interested in the lifecycle behaviour
        }

        @Override
        protected EventEvaluator<Object> buildEventEvaluator() {
            // no‑op evaluator – not used in this test
            return null;
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Return a simple PatternLayout; the pattern itself is irrelevant for this test.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            // The layout needs a context; the base class will set it later if required.
            return layout;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create the appender and start it so that the internal
        // "started" flag becomes true.
        TestSMTPAppender appender = new TestSMTPAppender();
        assertFalse("Pre‑condition: appender should not be started", appender.isStarted());

        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Act: stop the appender.
        appender.stop();

        // Assert: the started flag must be cleared.
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // Additional sanity check: calling stop() again must not throw and
        // must leave the flag false.
        appender.stop();
        assertFalse("Appender should remain not started after a second stop()", appender.isStarted());
    }
}
