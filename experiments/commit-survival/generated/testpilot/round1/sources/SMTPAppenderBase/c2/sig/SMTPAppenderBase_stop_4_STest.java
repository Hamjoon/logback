package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SMTPAppenderBase_stop_4_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String getSubject() {
            return "test-subject";
        }

        @Override
        protected String getFrom() {
            return "from@example.com";
        }

        @Override
        protected String getTo() {
            return "to@example.com";
        }

        @Override
        protected String getSMTPHost() {
            return "localhost";
        }

        @Override
        protected int getSMTPPort() {
            return 25;
        }
    }

    @Test
    public void testStop() {
        // Create the appender instance
        TestSMTPAppender appender = new TestSMTPAppender();

        // Mock Layout and EventEvaluator
        @SuppressWarnings("unchecked")
        Layout<Object> layout = mock(Layout.class);
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = mock(EventEvaluator.class);

        // Stub required layout methods
        when(layout.getContentType()).thenReturn("text/plain");
        // layout.start() and layout.stop() are void; no need to stub further

        // Set the mocked collaborators
        appender.setLayout(layout);
        appender.setEvaluator(evaluator);
        appender.setBufferSize(10); // small buffer for the test

        // Start the appender – this should initialise the cyclic buffer and mark the appender as started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Verify that the cyclic buffer has been created
        CyclicBuffer<Object> buffer = appender.cyclicBuffer;
        assertNotNull("CyclicBuffer should be initialised on start()", buffer);
        assertEquals("CyclicBuffer should be empty initially", 0, buffer.getLength());

        // Append a few events to populate the buffer
        appender.doAppend(new Object());
        appender.doAppend(new Object());
        assertEquals("CyclicBuffer should contain two events", 2, buffer.getLength());

        // Now stop the appender
        appender.stop();

        // After stop, the appender must no longer be started
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // The cyclic buffer must be cleared
        assertEquals("CyclicBuffer should be cleared after stop()", 0, buffer.getLength());

        // Verify that the evaluator's stop method was invoked
        verify(evaluator, times(1)).stop();

        // Verify that the layout's stop method was invoked
        verify(layout, times(1)).stop();
    }
}
