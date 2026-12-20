package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBase_append_2_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that records
     * calls to {@code subAppend} and {@code sendBuffer}.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        boolean subAppendCalled = false;
        Object subAppendEvent = null;

        boolean sendBufferCalled = false;
        Object sendBufferEvent = null;
        CyclicBuffer<Object> sentBuffer = null;

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object event) {
            subAppendCalled = true;
            subAppendEvent = event;
            // mimic the real behaviour: add the event to the buffer
            cb.add(event);
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb, Object event) {
            sendBufferCalled = true;
            sendBufferEvent = event;
            sentBuffer = cb;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // for the purpose of the test we want the buffer to be removed
            return true;
        }

        @Override
        public boolean checkEntryConditions() {
            // always true for the test
            return true;
        }

        /**
         * The abstract method required by {@link SMTPAppenderBase}.  For this
         * test a trivial {@link Layout} implementation is sufficient.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }

                @Override
                public boolean isStarted() {
                    return true;
                }
            };
        }
    }

    @Test
    public void testAppend() {
        // ----- arrange -------------------------------------------------------
        Object event = new Object();

        // mock discriminator
        @SuppressWarnings("unchecked")
        Discriminator<Object> discriminator = Mockito.mock(Discriminator.class);
        Mockito.when(discriminator.getDiscriminatingValue(event)).thenReturn("key");

        // mock evaluator that always returns true
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator.evaluate(event)).thenReturn(true);

        // a real cyclic buffer (capacity 10)
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(10);

        // mock tracker
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> tracker = Mockito.mock(CyclicBufferTracker.class);
        Mockito.when(tracker.getOrCreate(Mockito.eq("key"), Mockito.anyLong()))
               .thenReturn(buffer);
        Mockito.when(tracker.getComponentCount()).thenReturn(1);
        Mockito.doNothing().when(tracker).endOfLife(Mockito.eq("key"));
        Mockito.doNothing().when(tracker).removeStaleComponents(Mockito.anyLong());

        // instantiate the concrete appender and inject the mocks
        TestAppender appender = new TestAppender();
        appender.discriminator = discriminator;
        appender.eventEvaluator = evaluator;
        appender.cbTracker = tracker;
        appender.asynchronousSending = false;               // synchronous sending
        appender.delayBetweenStatusMessages = 0L;           // force status message
        appender.lastTrackerStatusPrint = 0L;
        appender.setName("TEST");                           // use public setter

        // ----- act -----------------------------------------------------------
        appender.append(event);

        // ----- assert --------------------------------------------------------
        // subAppend must have been invoked and the event added to the buffer
        assertTrue("subAppend should have been called", appender.subAppendCalled);
        assertSame("subAppend should receive the original event", event, appender.subAppendEvent);
        assertEquals("buffer should contain the event after subAppend", 1, buffer.length());

        // because the evaluator returned true, sendBuffer must be called
        assertTrue("sendBuffer should have been called", appender.sendBufferCalled);
        assertSame("sendBuffer should receive the original event", event, appender.sendBufferEvent);
        assertNotNull("sent buffer should not be null", appender.sentBuffer);
        // the sent buffer is a clone of the original buffer at the moment of sending
        assertEquals("sent buffer should contain the same number of events as original",
                     1, appender.sentBuffer.length());

        // after sending, the original buffer must have been cleared
        assertEquals("original buffer must be cleared after sending", 0, buffer.length());

        // endOfLife must be invoked because eventMarksEndOfLife returns true
        Mockito.verify(tracker).endOfLife("key");

        // stale components removal must be invoked
        Mockito.verify(tracker).removeStaleComponents(Mockito.anyLong());
    }
}
