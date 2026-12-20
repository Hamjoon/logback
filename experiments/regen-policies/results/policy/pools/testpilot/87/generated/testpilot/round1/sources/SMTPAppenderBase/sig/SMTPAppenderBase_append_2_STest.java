package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code append(E)} method of {@link SMTPAppenderBase}.
 * The test verifies two behaviours:
 * <ul>
 *   <li>The event is stored in the internal {@link CyclicBuffer} when the evaluator returns {@code false}.</li>
 *   <li>The {@code sendBuffer} hook is invoked when the evaluator returns {@code true}.</li>
 * </ul>
 */
public class SMTPAppenderBase_append_2_STest {

    @Test
    public void testAppend() throws Exception {
        // -------------------------------------------------
        // 1. Evaluator returns false → event should be buffered
        // -------------------------------------------------
        TestSMTPAppender appenderNoSend = new TestSMTPAppender();
        appenderNoSend.setLayout(new SimpleLayout());

        @SuppressWarnings("unchecked")
        EventEvaluator<ILoggingEvent> evalFalse = Mockito.mock(EventEvaluator.class);
        Mockito.when(evalFalse.evaluate(Mockito.any())).thenReturn(false);
        appenderNoSend.setEvaluator(evalFalse);
        appenderNoSend.start();

        ILoggingEvent mockEvent1 = Mockito.mock(ILoggingEvent.class);
        appenderNoSend.append(mockEvent1);

        // Access the protected cyclicBuffer field via reflection
        Field bufferField = SMTPAppenderBase.class.getDeclaredField("cyclicBuffer");
        bufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<ILoggingEvent> buffer1 = (CyclicBuffer<ILoggingEvent>) bufferField.get(appenderNoSend);
        assertEquals("Buffer should contain exactly one event", 1, buffer1.length());

        // -------------------------------------------------
        // 2. Evaluator returns true → sendBuffer should be called
        // -------------------------------------------------
        TestSMTPAppender appenderSend = new TestSMTPAppender();
        appenderSend.setLayout(new SimpleLayout());

        @SuppressWarnings("unchecked")
        EventEvaluator<ILoggingEvent> evalTrue = Mockito.mock(EventEvaluator.class);
        Mockito.when(evalTrue.evaluate(Mockito.any())).thenReturn(true);
        appenderSend.setEvaluator(evalTrue);
        appenderSend.start();

        ILoggingEvent mockEvent2 = Mockito.mock(ILoggingEvent.class);
        appenderSend.append(mockEvent2);

        assertTrue("sendBuffer should have been invoked when evaluator returns true",
                appenderSend.sendBufferCalled);
    }

    /**
     * Minimal {@link Layout} implementation that simply returns a constant string.
     */
    static class SimpleLayout implements Layout<ILoggingEvent> {
        @Override public String doLayout(ILoggingEvent event) { return "test-message"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
    }

    /**
     * Concrete subclass of {@link SMTPAppenderBase} that records whether {@code sendBuffer}
     * has been invoked. This allows us to test the protected {@code append} logic without
     * needing a real SMTP server.
     */
    static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {
        boolean sendBufferCalled = false;

        @Override
        protected void sendBuffer(CyclicBuffer<ILoggingEvent> cb) {
            // Record the invocation; we deliberately do not attempt to send e‑mail.
            sendBufferCalled = true;
        }

        // Expose the protected start() to ensure proper initialization.
        @Override
        public void start() {
            super.start();
        }
    }
}
