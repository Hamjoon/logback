package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SMTPAppenderBase#append(Object)}.
 */
public class SMTPAppenderBase_append_2_SBDTest {

    /**
     * A very small {@link DeferredProcessingAware} implementation used for the test.
     */
    private static class SimpleEvent implements DeferredProcessingAware {
        private boolean prepared = false;

        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }

        @Override
        public String toString() {
            return "SimpleEvent";
        }
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that records the
     * buffer passed to {@code sendBuffer} and always marks the event as the end of its life.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<SimpleEvent> {

        /** Captured buffer that was sent synchronously. */
        CyclicBuffer<SimpleEvent> capturedBuffer;

        /** Expose the internal tracker for assertions. */
        int getTrackedComponentCount() {
            return cbTracker.getComponentCount();
        }

        @Override
        protected void subAppend(CyclicBuffer<SimpleEvent> cb, SimpleEvent eventObject) {
            // Default behaviour: add the event to the buffer.
            cb.add(eventObject);
        }

        @Override
        protected void sendBuffer(CyclicBuffer<SimpleEvent> cb, SimpleEvent eventObject) {
            // Record the buffer that would be sent.
            capturedBuffer = cb;
        }

        @Override
        protected boolean eventMarksEndOfLife(SimpleEvent eventObject) {
            // For the purpose of this test we want the buffer to be removed after sending.
            return true;
        }

        // The abstract method from AppenderBase – not used in this test.
        @Override
        protected void append(SimpleEvent eventObject) {
            super.append(eventObject);
        }
    }

    @Test
    public void testAppend() throws EvaluationException {
        // --------------------------------------------------------------------
        // Set up the appender with a mock discriminator and evaluator.
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // Context required by AppenderBase.
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Mock discriminator – always returns the same key.
        @SuppressWarnings("unchecked")
        Discriminator<SimpleEvent> discriminator = (Discriminator<SimpleEvent>) Mockito.mock(Discriminator.class);
        Mockito.when(discriminator.getDiscriminatingValue(Mockito.any())).thenReturn("testKey");
        appender.setDiscriminator(discriminator);

        // Mock evaluator – always evaluates to true, triggering a send.
        @SuppressWarnings("unchecked")
        EventEvaluator<SimpleEvent> evaluator = (EventEvaluator<SimpleEvent>) Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator.evaluate(Mockito.any())).thenReturn(true);
        appender.setEvaluator(evaluator);

        // Ensure synchronous sending for deterministic testing.
        appender.setAsynchronousSending(false);

        // Start the appender (initialises internal structures such as cbTracker).
        appender.start();

        // --------------------------------------------------------------------
        // Create a simple event.
        // --------------------------------------------------------------------
        SimpleEvent event = new SimpleEvent();

        // --------------------------------------------------------------------
        // Invoke the method under test.
        // --------------------------------------------------------------------
        appender.append(event);

        // --------------------------------------------------------------------
        // Verify that the buffer was sent synchronously and contained the event.
        // --------------------------------------------------------------------
        assertNotNull("sendBuffer should have been called and capturedBuffer set", appender.capturedBuffer);
        assertEquals("Captured buffer should contain exactly one event", 1, appender.capturedBuffer.length());

        // --------------------------------------------------------------------
        // Verify that the buffer was cleared and the tracker removed the component
        // because eventMarksEndOfLife returned true.
        // --------------------------------------------------------------------
        assertEquals("After processing, no buffers should be tracked", 0, appender.getTrackedComponentCount());

        // --------------------------------------------------------------------
        // Verify that no error was recorded (errorCount stays at 0).
        // --------------------------------------------------------------------
        assertEquals("errorCount should remain zero", 0, appender.errorCount);
    }
}
