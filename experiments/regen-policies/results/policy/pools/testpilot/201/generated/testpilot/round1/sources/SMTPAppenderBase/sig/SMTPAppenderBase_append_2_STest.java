package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.Level;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBase_append_2_STest {

    /**
     * Concrete subclass that makes the protected members of {@link SMTPAppenderBase}
     * accessible for the test.
     */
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
        assertSame("The stored event must be the same instance that was appended", event, buffer.get(0));

        // --------------------------------------------------------------------
        // Verify – the evaluator must have been consulted exactly once
        // --------------------------------------------------------------------
        Mockito.verify(evaluator, Mockito.times(1)).evaluate(event);
    }
}
