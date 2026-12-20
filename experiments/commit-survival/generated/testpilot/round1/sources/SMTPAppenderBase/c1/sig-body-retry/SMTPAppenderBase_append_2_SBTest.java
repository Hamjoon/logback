package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#append(Object)}.
 */
public class SMTPAppenderBase_append_2_SBTest {

    /** Simple dummy event used for the test. */
    static class DummyEvent {
        final String msg;
        DummyEvent(String msg) { this.msg = msg; }
    }

    /**
     * Concrete subclass of {@link SMTPAppenderBase} that records calls to the
     * protected methods we want to verify.
     */
    static class TestSMTPAppender extends SMTPAppenderBase<DummyEvent> {

        boolean subAppendCalled = false;
        CyclicBuffer<DummyEvent> sentBuffer = null;
        DummyEvent sentEvent = null;

        @Override
        public boolean checkEntryConditions() {
            // always allow processing for the test
            return true;
        }

        @Override
        protected void subAppend(CyclicBuffer<DummyEvent> cb, DummyEvent eventObject) {
            subAppendCalled = true;
            // mimic the normal behaviour of adding the event to the buffer
            cb.add(eventObject);
        }

        @Override
        protected void sendBuffer(CyclicBuffer<DummyEvent> cb, DummyEvent eventObject) {
            // capture the buffer that would be sent synchronously
            sentBuffer = cb;
            sentEvent = eventObject;
        }

        @Override
        protected boolean eventMarksEndOfLife(DummyEvent eventObject) {
            // for this test we do not want the buffer to be removed early
            return false;
        }

        // --------------------------------------------------------------------
        // Required abstract methods from SMTPAppenderBase
        // --------------------------------------------------------------------
        @Override
        protected Layout<DummyEvent> makeSubjectLayout() {
            // a minimal Layout implementation – not used in this test
            return new Layout<DummyEvent>() {
                @Override
                public String doLayout(DummyEvent event) { return ""; }
                @Override
                public void start() {}
                @Override
                public void stop() {}
                @Override
                public boolean isStarted() { return true; }
                @Override
                public String getContentType() { return "text/plain"; }
            };
        }

        @Override
        protected Layout<DummyEvent> makeBodyLayout() {
            // a minimal Layout implementation – not used in this test
            return new Layout<DummyEvent>() {
                @Override
                public String doLayout(DummyEvent event) { return ""; }
                @Override
                public void start() {}
                @Override
                public void stop() {}
                @Override
                public boolean isStarted() { return true; }
                @Override
                public String getContentType() { return "text/plain"; }
            };
        }

        @Override
        protected Layout<DummyEvent> makeNewToPatternLayout(String pattern) {
            // not needed for this test; return null
            return null;
        }

        // expose the protected tracker for assertions
        CyclicBufferTracker<DummyEvent> getTracker() {
            return this.cbTracker;
        }
    }

    @Test
    public void testAppend() {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // a simple discriminator that always returns the same key
        Discriminator<DummyEvent> discriminator = new Discriminator<DummyEvent>() {
            @Override public String getDiscriminatingValue(DummyEvent event) { return "testKey"; }
            @Override public String getKey() { return "testDiscriminator"; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };
        appender.setDiscriminator(discriminator);

        // mock evaluator that always evaluates to true (triggering a send)
        @SuppressWarnings("unchecked")
        EventEvaluator<DummyEvent> evaluator = (EventEvaluator<DummyEvent>) Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator.evaluate(Mockito.any())).thenReturn(true);
        appender.setEvaluator(evaluator);          // <-- correct method name

        // we want synchronous sending for deterministic testing
        appender.setAsynchronousSending(false);

        // small buffer size – enough for a single event
        appender.setBufferSize(5);

        // a minimal context mock (required for start())
        appender.setContext(Mockito.mock(ch.qos.logback.core.Context.class));

        // initialise internal structures
        appender.start();

        DummyEvent event = new DummyEvent("hello world");

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        appender.append(event);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // subAppend must have been invoked and the event added to the original buffer
        assertTrue("subAppend should have been called", appender.subAppendCalled);

        // after evaluation the buffer should have been cloned and sent synchronously
        assertNotNull("sendBuffer should have received a buffer", appender.sentBuffer);
        assertEquals("sent buffer must contain exactly one event", 1, appender.sentBuffer.length());
        assertSame("the event inside the sent buffer must be the original event",
                event, appender.sentBuffer.get(0));

        // the original buffer must have been cleared after cloning
        CyclicBuffer<DummyEvent> original = appender.getTracker()
                .getOrCreate("testKey", System.currentTimeMillis());
        assertEquals("original buffer must be cleared after sending", 0, original.length());

        // verify that the evaluator was indeed consulted
        Mockito.verify(evaluator, Mockito.times(1)).evaluate(event);
    }
}
