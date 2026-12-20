package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SMTPAppenderBase_append_2_SBTest {

    /**
     * Verify the core logic of {@link SMTPAppenderBase#append(Object)} when
     * <ul>
     *   <li>entry conditions are satisfied,</li>
     *   <li>the discriminator returns a key,</li>
     *   <li>the event evaluator evaluates to {@code true}, and</li>
     *   <li>synchronous sending is configured.</li>
     * </ul>
     * The test checks that:
     * <ol>
     *   <li>the event is added to the cyclic buffer,</li>
     *   <li>the buffer is cloned and passed to {@code sendBuffer},</li>
     *   <li>the original buffer is cleared after sending, and</li>
     *   <li>no asynchronous work is scheduled.</li>
     * </ol>
     */
    @Test
    public void testAppend() {
        // -----------------------------------------------------------------
        // 1. Build a concrete SMTPAppenderBase instance that records calls.
        // -----------------------------------------------------------------
        class TestAppender extends SMTPAppenderBase<String> {
            boolean sendBufferCalled = false;
            CyclicBuffer<String> sentBuffer = null;
            String sentEvent = null;

            @Override
            protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
                // The default behaviour of SMTPAppenderBase is to add the event
                // to the cyclic buffer. We mimic that.
                cb.add(eventObject);
            }

            @Override
            protected void sendBuffer(CyclicBuffer<String> cb, String eventObject) {
                // Record that the method was invoked and capture arguments.
                sendBufferCalled = true;
                sentBuffer = cb;
                sentEvent = eventObject;
            }

            // The abstract start/stop methods are already implemented in
            // AppenderBase, no further work is required for this test.
        }

        // -----------------------------------------------------------------
        // 2. Prepare the supporting infrastructure (context, discriminator,
        //    evaluator, tracker, etc.).
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Context (required for internal logging and executor service)
        appender.setContext(new ContextBase());

        // Name (used only for informational messages)
        appender.setName("TEST");

        // Discriminator – we use the default implementation that simply
        // returns a constant value.
        DefaultDiscriminator<String> discriminator = new DefaultDiscriminator<>();
        discriminator.setKey("testKey");
        discriminator.setDefaultValue("default");
        discriminator.start(); // required before use
        appender.setDiscriminator(discriminator);

        // Event evaluator – mock that always returns true.
        @SuppressWarnings("unchecked")
        EventEvaluator<String> evaluator = (EventEvaluator<String>) org.mockito.Mockito.mock(EventEvaluator.class);
        org.mockito.Mockito.when(evaluator.evaluate(org.mockito.Mockito.anyString())).thenReturn(true);
        appender.setEventEvaluator(evaluator);

        // Buffer size – small value is enough for the test.
        appender.setBufferSize(10);

        // Use the default (synchronous) sending mode.
        appender.setAsynchronousSending(false);

        // Initialise the internal tracker.
        appender.start(); // triggers internal initialisation

        // -----------------------------------------------------------------
        // 3. Execute the method under test.
        // -----------------------------------------------------------------
        String testEvent = "TEST-EVENT";
        appender.append(testEvent);

        // -----------------------------------------------------------------
        // 4. Verify the expected interactions and state.
        // -----------------------------------------------------------------
        // a) subAppend should have added the event to the buffer.
        //    The buffer is internal, but we can infer its content from the
        //    buffer that was handed to sendBuffer (the clone).
        assertTrue("sendBuffer must have been called", appender.sendBufferCalled);
        assertNotNull("sent buffer must not be null", appender.sentBuffer);
        assertEquals("sent buffer must contain exactly one event", 1, appender.sentBuffer.length());
        assertEquals("sent buffer must contain the original event", testEvent, appender.sentBuffer.get(0));

        // b) The original buffer must have been cleared after cloning.
        //    Retrieve the original buffer via the tracker.
        CyclicBufferTracker<String> tracker = appender.getCyclicBufferTracker();
        // The key used by the discriminator for this event is the default value.
        String key = discriminator.getDiscriminatingValue(testEvent);
        CyclicBuffer<String> original = tracker.getOrCreate(key, System.currentTimeMillis());
        assertEquals("original buffer must be empty after append", 0, original.length());

        // c) No asynchronous future should have been created.
        assertNull("asynchronousSendingFuture must be null for synchronous mode",
                appender.getAsynchronousSendingFuture());

        // d) The evaluator was indeed consulted.
        org.mockito.Mockito.verify(evaluator, org.mockito.Mockito.times(1)).evaluate(testEvent);
    }
}
