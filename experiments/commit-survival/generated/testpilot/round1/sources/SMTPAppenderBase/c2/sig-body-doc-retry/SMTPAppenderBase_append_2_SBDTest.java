package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SMTPAppenderBase_append_2_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that records the
     * buffer passed to {@code sendBuffer} so that we can assert on it.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // Captured arguments from sendBuffer
        CyclicBuffer<Object> sentBuffer;
        Object sentEvent;

        // Simple layout mocks – not used by the test logic
        private final Layout<Object> layout = Mockito.mock(Layout.class);
        private final Layout<Object> subjectLayout = Mockito.mock(Layout.class);

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object event) {
            // The default behaviour of SMTPAppenderBase is to add the event to the buffer.
            cb.add(event);
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb, Object event) {
            // Record the arguments for later verification.
            this.sentBuffer = cb;
            this.sentEvent = event;
        }

        @Override
        public Layout<Object> getLayout() {
            return layout;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return subjectLayout;
        }

        /**
         * Required by {@link SMTPAppenderBase}. For the purpose of this test we simply
         * return a mock {@link Layout}.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return Mockito.mock(Layout.class);
        }

        /** Helper to expose the internal buffer for a given discriminator key. */
        CyclicBuffer<Object> getBufferForKey(String key) {
            // The tracker creates the buffer if it does not exist; after a normal append it will exist.
            return this.cbTracker.getOrCreate(key, System.currentTimeMillis());
        }
    }

    @Test
    public void testAppend() {
        // --------------------------------------------------------------------
        // Arrange – create and configure the test appender
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setName("TEST");

        // Discriminator that always returns the same key
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<Object>() {
            @Override
            public String getDiscriminatingValue(Object event) {
                return "myKey";
            }
        };
        appender.setDiscriminator(discriminator);

        // EventEvaluator that always evaluates to true (triggers sending)
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator.evaluate(Mockito.any())).thenReturn(true);
        // The method name in SMTPAppenderBase is setEvaluator, not setEventEvaluator
        appender.setEvaluator(evaluator);

        // Small buffer size – enough for a single event
        appender.setBufferSize(5);

        // Start the appender so that internal structures (e.g., cbTracker) are created
        appender.start();

        // --------------------------------------------------------------------
        // Act – append a single event
        // --------------------------------------------------------------------
        Object event = new Object();
        appender.append(event);

        // --------------------------------------------------------------------
        // Assert – verify that sendBuffer was invoked with a clone containing the event
        // --------------------------------------------------------------------
        assertNotNull("sendBuffer should have been called and captured a buffer", appender.sentBuffer);
        assertEquals("The cloned buffer should contain exactly one event", 1, appender.sentBuffer.length());
        assertSame("The event inside the cloned buffer must be the one we appended", event, appender.sentBuffer.get(0));
        assertSame("The event passed to sendBuffer must be the original event", event, appender.sentEvent);

        // The original buffer held by the tracker must have been cleared after cloning
        CyclicBuffer<Object> originalBuffer = appender.getBufferForKey("myKey");
        assertEquals("The original buffer should be empty after the append logic", 0, originalBuffer.length());

        // Clean up
        appender.stop();
    }
}
