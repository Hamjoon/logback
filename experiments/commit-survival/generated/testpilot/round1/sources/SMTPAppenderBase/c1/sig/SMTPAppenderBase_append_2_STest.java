package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_append_2_STest {

    /**
     * Concrete subclass of {@link SMTPAppenderBase} that records whether {@code sendBuffer()}
     * has been invoked.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {
        private boolean sent = false;

        @Override
        protected void sendBuffer() {
            sent = true; // simply record the call
        }

        boolean isSent() {
            return sent;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // mock layout – required for start()
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> layout = (Layout<ILoggingEvent>) Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(Mockito.any())).thenReturn("dummy");

        // mock evaluator – we will toggle its return value
        @SuppressWarnings("unchecked")
        EventEvaluator<ILoggingEvent> evaluator = (EventEvaluator<ILoggingEvent>) Mockito.mock(EventEvaluator.class);

        // mock logging events
        ILoggingEvent eventTrue = Mockito.mock(ILoggingEvent.class);
        ILoggingEvent eventFalse = Mockito.mock(ILoggingEvent.class);

        // configure appender
        appender.setLayout(layout);
        appender.setEvaluator(evaluator);
        appender.setBufferSize(5); // small buffer for the test
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // ----- act & assert – case where evaluator returns true ---------------
        Mockito.when(evaluator.evaluate(eventTrue)).thenReturn(true);
        appender.append(eventTrue);

        // verify that the event was stored in the cyclic buffer
        Field cbField = SMTPAppenderBase.class.getDeclaredField("cyclicBuffer");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<ILoggingEvent> cb = (CyclicBuffer<ILoggingEvent>) cbField.get(appender);
        assertEquals("Cyclic buffer should contain exactly one event", 1, cb.length());
        assertSame("Stored event should be the one appended", eventTrue, cb.get(0));

        // verify that sendBuffer() was invoked
        assertTrue("sendBuffer() should have been called when evaluator is true", appender.isSent());

        // reset flag for the next part
        // (create a fresh appender instance to avoid side‑effects of the previous send)
        appender = new TestSMTPAppender();
        appender.setLayout(layout);
        appender.setEvaluator(evaluator);
        appender.setBufferSize(5);
        appender.start();

        // ----- act & assert – case where evaluator returns false --------------
        Mockito.when(evaluator.evaluate(eventFalse)).thenReturn(false);
        appender.append(eventFalse);

        // buffer should still contain the event (append always stores it)
        cbField = SMTPAppenderBase.class.getDeclaredField("cyclicBuffer");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<ILoggingEvent> cb2 = (CyclicBuffer<ILoggingEvent>) cbField.get(appender);
        assertEquals("Cyclic buffer should contain exactly one event", 1, cb2.length());
        assertSame("Stored event should be the one appended", eventFalse, cb2.get(0));

        // sendBuffer() must NOT have been called
        assertFalse("sendBuffer() must NOT be called when evaluator is false", appender.isSent());
    }
}
