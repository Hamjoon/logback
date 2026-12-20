package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SMTPAppenderBase_stop_4_STest {

    /**
     * Minimal concrete subclass of the abstract {@link SMTPAppenderBase}.
     * All abstract methods are implemented with simple, deterministic behaviour
     * suitable for unit‑testing the stop logic.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String getTo() {
            return "to@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public int getSMTPPort() {
            return 25;
        }

        /**
         * The base class requires a concrete {@code PatternLayout} for the
         * {@code to} address.  For the test we simply create a layout, set the
         * supplied pattern and start it.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String toPattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(toPattern);
            pl.start();
            return pl;
        }

        /** Expose the protected {@code cyclicBuffer} for assertions. */
        public CyclicBuffer<Object> getCyclicBuffer() {
            return this.cyclicBuffer;
        }
    }

    @Test
    public void testStop() {
        // --------------------------------------------------------------------
        // Arrange – create appender and mock collaborators
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        @SuppressWarnings("unchecked")
        Layout<Object> layout = mock(Layout.class);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = mock(EventEvaluator.class);

        // Minimal stubbing required for the layout
        when(layout.getContentType()).thenReturn("text/plain");

        appender.setLayout(layout);
        appender.setEvaluator(evaluator);
        appender.setBufferSize(10);               // small buffer for the test

        // --------------------------------------------------------------------
        // Act – start the appender and feed a couple of events
        // --------------------------------------------------------------------
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        CyclicBuffer<Object> buffer = appender.getCyclicBuffer();
        assertNotNull("CyclicBuffer should be initialised on start()", buffer);
        assertEquals("CyclicBuffer should be empty initially", 0, buffer.getLength());

        appender.doAppend(new Object());
        appender.doAppend(new Object());
        assertEquals("CyclicBuffer should contain two events", 2, buffer.getLength());

        // --------------------------------------------------------------------
        // Act – stop the appender
        // --------------------------------------------------------------------
        appender.stop();

        // --------------------------------------------------------------------
        // Assert – verify stop semantics
        // --------------------------------------------------------------------
        assertFalse("Appender should not be started after stop()", appender.isStarted());
        assertEquals("CyclicBuffer should be cleared after stop()", 0, buffer.getLength());

        // Both collaborators must have been stopped exactly once
        verify(evaluator, times(1)).stop();
        verify(layout, times(1)).stop();
    }
}
