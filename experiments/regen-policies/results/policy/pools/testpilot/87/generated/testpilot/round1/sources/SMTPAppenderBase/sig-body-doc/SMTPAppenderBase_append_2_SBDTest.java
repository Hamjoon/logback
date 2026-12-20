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
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SMTPAppenderBase_append_2_SBDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that allows us
     * to exercise the {@code append(E)} method without dealing with the full
     * SMTP infrastructure.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private final EventEvaluator<Object> evaluator;
        private final Discriminator<Object> discriminator;
        private CyclicBuffer<Object> sentBuffer; // captures the buffer passed to sendBuffer

        TestSMTPAppender(EventEvaluator<Object> evaluator, Discriminator<Object> discriminator) {
            this.evaluator = evaluator;
            this.discriminator = discriminator;
        }

        /** Capture the buffer that would be sent. */
        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb, Object event) {
            this.sentBuffer = cb;
        }

        /** No‑op – layout is not needed for this test. */
        @Override
        protected Layout<Object> getLayout() {
            return null;
        }

        /** No‑op – subject layout is not needed for this test. */
        @Override
        protected Layout<Object> getSubjectLayout() {
            return null;
        }

        /** Return the evaluator supplied at construction time. */
        @Override
        protected EventEvaluator<Object> getEventEvaluator() {
            return evaluator;
        }

        /** Return the discriminator supplied at construction time. */
        @Override
        protected Discriminator<Object> getDiscriminator() {
            return discriminator;
        }

        /** The test does not need any special sub‑append logic – the default
         *  implementation simply adds the event to the cyclic buffer. */
        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object event) {
            cb.add(event);
        }

        /** For this test we never consider an event to mark the end of life. */
        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        /** Expose the captured buffer for assertions. */
        CyclicBuffer<Object> getSentBuffer() {
            return sentBuffer;
        }
    }

    @Test
    public void testAppend() throws EvaluationException {
        // --------------------------------------------------------------------
        // Arrange – create a mock evaluator that always returns true
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);
        Mockito.when(mockEvaluator.evaluate(Mockito.any())).thenReturn(true);

        // --------------------------------------------------------------------
        // Arrange – a simple discriminator that always returns the same key
        // --------------------------------------------------------------------
        Discriminator<Object> discriminator = new DefaultDiscriminator<Object>() {
            @Override
            public String getDiscriminatingValue(Object event) {
                return "testKey";
            }
        };

        // --------------------------------------------------------------------
        // Arrange – instantiate the concrete appender and configure it
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender(mockEvaluator, discriminator);
        appender.setBufferSize(5);               // small cyclic buffer
        appender.setAsynchronousSending(false); // force synchronous sending
        appender.start();                       // initialise internal structures

        // --------------------------------------------------------------------
        // Act – append a dummy event
        // --------------------------------------------------------------------
        Object dummyEvent = new Object();
        appender.append(dummyEvent);

        // --------------------------------------------------------------------
        // Assert – the evaluator must have been consulted
        // --------------------------------------------------------------------
        Mockito.verify(mockEvaluator, Mockito.times(1)).evaluate(dummyEvent);

        // --------------------------------------------------------------------
        // Assert – the buffer that was sent must contain exactly the event we
        //          appended, and the original buffer must have been cleared.
        // --------------------------------------------------------------------
        CyclicBuffer<Object> sent = appender.getSentBuffer();
        assertNotNull("sendBuffer should have been invoked", sent);
        assertThat("sent buffer should contain exactly one event", sent.size(), is(1));
        assertSame("the event inside the sent buffer must be the original event",
                dummyEvent, sent.get(0));

        // The original buffer (identified by the discriminator key) must now be empty.
        CyclicBuffer<Object> original = appender.cbTracker.getOrCreate("testKey", System.currentTimeMillis());
        assertThat("original buffer must be cleared after successful evaluation", original.size(), is(0));
    }
}
