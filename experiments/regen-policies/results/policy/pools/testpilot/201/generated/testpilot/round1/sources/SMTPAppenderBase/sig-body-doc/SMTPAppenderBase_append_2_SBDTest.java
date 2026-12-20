package ch.qos.logback.core.net;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.core.CyclicBuffer;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;

public class SMTPAppenderBase_append_2_SBDTest {

    /**
     * Concrete SMTPAppenderBase used for testing. It records whether {@code sendBuffer}
     * was invoked and captures the buffer and event passed to it.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<LoggingEvent> {

        boolean sendBufferCalled = false;
        CyclicBuffer<LoggingEvent> sentBuffer = null;
        LoggingEvent sentEvent = null;

        @Override
        protected void subAppend(CyclicBuffer<LoggingEvent> cb, LoggingEvent eventObject) {
            // Default behaviour – just add the event to the cyclic buffer.
            cb.add(eventObject);
        }

        @Override
        protected void sendBuffer(CyclicBuffer<LoggingEvent> cb, LoggingEvent eventObject) {
            sendBufferCalled = true;
            sentBuffer = cb;
            sentEvent = eventObject;
        }

        /** expose the protected tracker for assertions */
        CyclicBufferTracker<LoggingEvent> getTracker() {
            return this.cbTracker;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build the test appender and its collaborators
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // a) Context (required by the base class)
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // b) Discriminator – always returns the same key
        @SuppressWarnings("unchecked")
        Discriminator<LoggingEvent> discriminator = (Discriminator<LoggingEvent>) Mockito.mock(Discriminator.class);
        Mockito.when(discriminator.getDiscriminatingValue(Mockito.any(LoggingEvent.class)))
               .thenReturn("testKey");
        appender.setDiscriminator(discriminator);

        // c) EventEvaluator – returns true so that the buffer is sent
        @SuppressWarnings("unchecked")
        EventEvaluator<LoggingEvent> evaluator = (EventEvaluator<LoggingEvent>) Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator.evaluate(Mockito.any(LoggingEvent.class))).thenReturn(true);
        appender.setEventEvaluator(evaluator);

        // d) Miscellaneous configuration
        appender.setBufferSize(5);               // small buffer, easy to reason about
        appender.setAsynchronousSending(false); // force synchronous sending
        appender.start();                        // initialise internal structures

        // --------------------------------------------------------------------
        // 2. Create a LoggingEvent to feed into the appender
        // --------------------------------------------------------------------
        Logger logger = (Logger) org.slf4j.LoggerFactory.getLogger("testLogger");
        LoggingEvent event = new LoggingEvent(
                Logger.FQCN,
                logger,
                Level.INFO,
                "test message",
                null,
                null);

        // --------------------------------------------------------------------
        // 3. Invoke the method under test
        // --------------------------------------------------------------------
        appender.append(event);

        // --------------------------------------------------------------------
        // 4. Verify that sendBuffer was called with a buffer that contains the event
        // --------------------------------------------------------------------
        assertTrue("sendBuffer should have been invoked", appender.sendBufferCalled);
        assertNotNull("sent buffer must not be null", appender.sentBuffer);
        assertEquals("sent buffer must contain exactly one event", 1, appender.sentBuffer.length());
        assertSame("the event inside the sent buffer must be the original event",
                event, appender.sentBuffer.get(0));
        assertSame("the event passed to sendBuffer must be the original event",
                event, appender.sentEvent);

        // --------------------------------------------------------------------
        // 5. Verify that the original cyclic buffer has been cleared after sending
        // --------------------------------------------------------------------
        CyclicBufferTracker<LoggingEvent> tracker = appender.getTracker();
        CyclicBuffer<LoggingEvent> originalBuffer = tracker.getOrCreate("testKey", System.currentTimeMillis());
        assertEquals("original buffer must be cleared after successful send", 0, originalBuffer.length());

        // --------------------------------------------------------------------
        // 6. Verify that the tracker status message logic does not interfere
        //    (simply ensure no exception was thrown and the test reaches this point)
        // --------------------------------------------------------------------
        // No further assertions needed – reaching this line means the method behaved
        // without throwing unexpected exceptions.
    }
}
