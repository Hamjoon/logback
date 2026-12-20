package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SMTPAppenderBase_append_2_SBTest {

    @Test
    public void testAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy event
        Object event = new Object();

        // a simple layout (required by the abstract base class)
        Layout<Object> layout = mock(Layout.class);
        when(layout.doLayout(event)).thenReturn(event.toString());

        // a discriminator that always returns the same key
        Discriminator<Object> discriminator = new DefaultDiscriminator<Object>() {
            @Override
            public String getDiscriminatingValue(Object event) {
                return "fixedKey";
            }
        };

        // an evaluator that always evaluates to true
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = mock(EventEvaluator.class);
        when(evaluator.evaluate(event)).thenReturn(true);

        // a real cyclic buffer tracker with a small buffer size
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>(5);

        // the appender under test – a concrete subclass that records calls
        TestSMTPAppender appender = new TestSMTPAppender(layout);
        appender.setBufferSize(5);
        appender.setDiscriminator(discriminator);
        appender.setCyclicBufferTracker(tracker);
        appender.setEventEvaluator(evaluator);
        appender.setAsynchronousSending(false); // force synchronous sending

        // ----- act -----------------------------------------------------------
        appender.append(event);

        // ----- assert ---------------------------------------------------------
        // 1. sendBuffer must have been invoked exactly once
        assertTrue("sendBuffer should have been called", appender.sendBufferCalled);
        // 2. the buffer handed to sendBuffer must contain the original event
        assertNotNull("buffer passed to sendBuffer must not be null", appender.sentBuffer);
        assertEquals("sent buffer should contain exactly one event", 1, appender.sentBuffer.length());
        assertSame("sent buffer must contain the original event", event, appender.sentBuffer.get(0));
        // 3. after sending, the original buffer stored in the tracker must be empty
        CyclicBuffer<Object> original = tracker.getOrCreate("fixedKey", System.currentTimeMillis());
        assertEquals("original buffer must have been cleared after sending", 0, original.length());
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that
     * records when {@code sendBuffer} is called and stores the buffer that
     * was sent. All abstract/required methods are implemented in the simplest
     * possible way.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private final Layout<Object> layout;
        volatile boolean sendBufferCalled = false;
        volatile CyclicBuffer<Object> sentBuffer = null;

        TestSMTPAppender(Layout<Object> layout) {
            this.layout = layout;
        }

        @Override
        protected Layout<Object> getLayout() {
            return layout;
        }

        @Override
        protected boolean checkEntryConditions() {
            // always allow processing
            return true;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // simply add the event to the cyclic buffer
            cb.add(eventObject);
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // for this test we never end‑of‑life the buffer
            return false;
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb, Object eventObject) {
            // record the call for assertions
            sendBufferCalled = true;
            sentBuffer = cb;
        }

        // The following methods are protected in the superclass but are
        // package‑private in the test class, so we expose simple setters that
        // delegate to the superclass fields.
        @Override
        public void setDiscriminator(Discriminator<Object> discriminator) {
            super.setDiscriminator(discriminator);
        }

        @Override
        public void setCyclicBufferTracker(CyclicBufferTracker<Object> tracker) {
            super.setCyclicBufferTracker(tracker);
        }

        @Override
        public void setEventEvaluator(EventEvaluator<Object> evaluator) {
            super.setEventEvaluator(evaluator);
        }

        @Override
        public void setAsynchronousSending(boolean async) {
            super.setAsynchronousSending(async);
        }

        @Override
        public void setBufferSize(int size) {
            super.setBufferSize(size);
        }
    }
}
