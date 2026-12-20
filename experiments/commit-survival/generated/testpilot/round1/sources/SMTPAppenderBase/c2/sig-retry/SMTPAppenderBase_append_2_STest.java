package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_append_2_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}. It records
     * calls to {@code sendBuffer} and provides reflective access to the
     * {@link CyclicBuffer} used by the base class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private final List<Object> sentEvents = new ArrayList<>();

        /* --------------------------------------------------------------------
         *  Required abstract methods – return dummy values that are not used
         *  by the test.
         * -------------------------------------------------------------------- */
        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public String getFrom() {
            return "from@test.com";
        }

        @Override
        public String getTo() {
            return "to@test.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public int getSMTPPort() {
            return 25;
        }

        /**
         * The base class requires a concrete implementation for creating a
         * {@code PatternLayout} for the {@code to} address.  The test never
         * uses this, so we simply return {@code null}.
         */
        @Override
        protected String makeNewToPatternLayout(String to) {
            return null;
        }

        /* --------------------------------------------------------------------
         *  Capture the events that would be sent via e‑mail.
         * -------------------------------------------------------------------- */
        @Override
        protected void sendBuffer(Object eventObject) {
            sentEvents.add(eventObject);
        }

        /** Expose the events that were “sent”. */
        List<Object> getSentEvents() {
            return sentEvents;
        }

        /** Obtain the internal {@link CyclicBuffer} via reflection. */
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> getCyclicBuffer() {
            try {
                Field f = SMTPAppenderBase.class.getDeclaredField("cyclicBuffer");
                f.setAccessible(true);
                return (CyclicBuffer<Object>) f.get(this);
            } catch (Exception e) {
                throw new IllegalStateException("Unable to access cyclicBuffer", e);
            }
        }

        /** Helper to expose the protected {@code setBufferSize} method. */
        void setBufferSizePublic(int size) {
            // the method in the superclass is protected; we can call it directly.
            super.setBufferSize(size);
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --------------------------------------------------------------------
        // Set‑up the appender with a small buffer and a mock evaluator.
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setBufferSizePublic(2); // small buffer for easy inspection

        // Dummy layout – required for start() but not used in this test.
        Layout<Object> dummyLayout = Mockito.mock(Layout.class);
        Mockito.when(dummyLayout.doLayout(Mockito.any())).thenReturn("dummy");
        appender.setLayout(dummyLayout);

        // Mock evaluator that we can program to return true or false.
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        appender.setEvaluator(evaluator);

        // Start the appender – this creates the cyclic buffer.
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // --------------------------------------------------------------------
        // 1) Evaluator returns true → sendBuffer should be invoked and the
        //    event must be stored in the cyclic buffer.
        // --------------------------------------------------------------------
        Object eventTrue = new Object();
        Mockito.when(evaluator.evaluate(eventTrue)).thenReturn(true);
        appender.append(eventTrue);

        // Verify that sendBuffer was called exactly once with the event.
        assertEquals("sendBuffer should have been called once", 1, appender.getSentEvents().size());
        assertSame("The event passed to sendBuffer must be the original event",
                eventTrue, appender.getSentEvents().get(0));

        // Verify that the cyclic buffer now contains the event.
        CyclicBuffer<Object> buffer = appender.getCyclicBuffer();
        assertNotNull("Cyclic buffer must be non‑null after start()", buffer);
        assertEquals("Cyclic buffer should contain one event", 1, buffer.length());
        assertSame("Event stored in cyclic buffer must be the original event",
                eventTrue, buffer.get(0));

        // --------------------------------------------------------------------
        // 2) Evaluator returns false → sendBuffer must NOT be invoked, but the
        //    event still has to be added to the cyclic buffer.
        // --------------------------------------------------------------------
        Object eventFalse = new Object();
        Mockito.when(evaluator.evaluate(eventFalse)).thenReturn(false);
        appender.append(eventFalse);

        // No additional sendBuffer call.
        assertEquals("sendBuffer should still have been called only once", 1, appender.getSentEvents().size());

        // Buffer now holds two events (the second one at index 1).
        assertEquals("Cyclic buffer should contain two events", 2, buffer.length());
        assertSame("Second event stored in cyclic buffer must be the original event",
                eventFalse, buffer.get(1));

        // --------------------------------------------------------------------
        // 3) Evaluator throws EvaluationException → the exception must be
        //    caught internally; the appender should continue without propagating.
        // --------------------------------------------------------------------
        Object eventException = new Object();
        Mockito.when(evaluator.evaluate(eventException))
                .thenThrow(new EvaluationException("forced", new RuntimeException()));

        // No exception should escape the append call.
        appender.append(eventException);

        // sendBuffer must still not be called for this event.
        assertEquals("sendBuffer should still have been called only once after exception", 1,
                appender.getSentEvents().size());

        // The event should still be added to the cyclic buffer (now the oldest
        // entry is dropped because bufferSize == 2).
        assertEquals("Cyclic buffer should still contain two events after overflow", 2, buffer.length());
        // The buffer now holds eventFalse (index 0) and eventException (index 1).
        assertSame("Oldest event should be the second appended event (eventFalse)",
                eventFalse, buffer.get(0));
        assertSame("Newest event should be the one that caused the exception",
                eventException, buffer.get(1));
    }
}
