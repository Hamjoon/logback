package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link SMTPAppenderBase}.
 *
 * <p>This test is written against the {@code logback‑core} artifact only.
 * The original test relied on classes from {@code logback‑classic}
 * (e.g. {@code ILoggingEvent}, {@code LoggingEvent}, {@code Level}) which are
 * not available in the current compilation environment.  To keep the test
 * self‑contained we provide minimal stub replacements for those types.</p>
 */
public class SMTPAppenderBase_append_2_STest {

    /* --------------------------------------------------------------------- *
     *  Minimal stubs that mimic the logback‑classic API used by the test.   *
     * --------------------------------------------------------------------- */

    /** Simple marker interface – stands in for {@code ch.qos.logback.classic.spi.ILoggingEvent}. */
    public interface ILoggingEvent { }

    /** Very small implementation of {@code ILoggingEvent} used by the test. */
    public static class LoggingEvent implements ILoggingEvent {
        private String loggerName;
        private Level level;
        private String message;

        public void setLoggerName(String loggerName) { this.loggerName = loggerName; }
        public void setLevel(Level level) { this.level = level; }
        public void setMessage(String message) { this.message = message; }

        // Getters are not required for the current test but are handy for debugging.
        public String getLoggerName() { return loggerName; }
        public Level getLevel() { return level; }
        public String getMessage() { return message; }
    }

    /** Minimal enum that mimics {@code ch.qos.logback.classic.Level}. */
    public enum Level {
        ERROR, WARN, INFO, DEBUG, TRACE
    }

    /* --------------------------------------------------------------------- *
     *  Concrete subclass that makes the protected members of                 *
     *  {@link SMTPAppenderBase} accessible for the test.                     *
     * --------------------------------------------------------------------- */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {

        @Override
        public void start() {
            // Initialise the cyclic buffer and mark the appender as started.
            // The real implementation checks many configuration properties; we
            // bypass those checks because they are irrelevant for the append logic.
            if (bufferSize <= 0) {
                bufferSize = 128;
            }
            this.cb = new CyclicBuffer<>(bufferSize);
            this.started = true;
        }

        /** Expose the cyclic buffer for assertions. */
        CyclicBuffer<ILoggingEvent> getBuffer() {
            return this.cb;
        }

        /**
         * The core {@code SMTPAppenderBase} declares this abstract method.
         * For the purpose of this test the layout is never used, so we can
         * safely return a no‑op layout implementation.
         */
        @Override
        protected Layout<ILoggingEvent> makeNewToPatternLayout(String pattern) {
            return new LayoutBase<ILoggingEvent>() {
                @Override
                public String doLayout(ILoggingEvent event) {
                    return "";
                }
            };
        }
    }

    @Test
    public void testAppend() {
        // --------------------------------------------------------------------
        // Arrange – create a mock evaluator that always returns true
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<ILoggingEvent> evaluator = Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator.evaluate(Mockito.any())).thenReturn(true);

        // --------------------------------------------------------------------
        // Arrange – configure the test appender
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setEvaluator(evaluator);
        appender.setBufferSize(2);   // small buffer to keep the test lightweight
        appender.start();            // initialise internal structures and mark started

        // --------------------------------------------------------------------
        // Arrange – create a simple logging event
        // --------------------------------------------------------------------
        LoggingEvent event = new LoggingEvent();
        event.setLoggerName("test.logger");
        event.setLevel(Level.ERROR);
        event.setMessage("sample message");

        // --------------------------------------------------------------------
        // Act – invoke the protected append method
        // --------------------------------------------------------------------
        appender.append(event);

        // --------------------------------------------------------------------
        // Assert – the event should be stored in the cyclic buffer
        // --------------------------------------------------------------------
        CyclicBuffer<ILoggingEvent> buffer = appender.getBuffer();
        assertEquals("Buffer should contain exactly one event", 1, buffer.length());
        assertSame("The stored event must be the same instance that was appended",
                event, buffer.get(0));

        // --------------------------------------------------------------------
        // Verify – the evaluator must have been consulted exactly once
        // --------------------------------------------------------------------
        Mockito.verify(evaluator, Mockito.times(1)).evaluate(event);
    }
}
