package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link SMTPAppenderBase#append(Object)}.
 * The test creates a concrete subclass of {@link SMTPAppenderBase},
 * configures it with a dummy layout and an {@link EventEvaluator}
 * that always returns {@code true}, starts the appender and then
 * invokes {@code append}.  The test verifies that the protected
 * {@code sendBuffer} method is called exactly once and that the
 * event is stored in the internal {@link CyclicBuffer}.
 */
public class SMTPAppenderBase_append_2_SDTest {

    /**
     * Very small POJO used as the logging event for the test.
     */
    private static class SimpleEvent {
        private final String message;

        SimpleEvent(String message) {
            this.message = message;
        }

        String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return message;
        }
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}
     * that provides no‑op implementations for all abstract members.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<SimpleEvent> {

        private final LayoutBase<SimpleEvent> layout;

        TestSMTPAppender(LayoutBase<SimpleEvent> layout) {
            this.layout = layout;
        }

        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String getTo() {
            return "to@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public int getSMTPPort() {
            return 25;
        }

        @Override
        public String getUsername() {
            return null;
        }

        @Override
        public String getPassword() {
            return null;
        }

        @Override
        public LayoutBase<SimpleEvent> getLayout() {
            return layout;
        }

        @Override
        protected void buildMessage(CyclicBuffer<SimpleEvent> cb) {
            // No‑op for the test – we only care about the call to sendBuffer.
        }

        @Override
        protected void sendBuffer(CyclicBuffer<SimpleEvent> cb) {
            // No‑op – the spy will verify that this method is invoked.
        }

        // The abstract method introduced in newer Logback versions.
        @Override
        protected LayoutBase<SimpleEvent> makeNewToPatternLayout(String pattern) {
            // Not needed for this test; return the existing layout.
            return layout;
        }
    }

    @Test
    public void testAppend() {
        // ----- arrange ---------------------------------------------------------
        // Simple layout that returns the raw message.
        LayoutBase<SimpleEvent> layout = new LayoutBase<SimpleEvent>() {
            @Override
            public String doLayout(SimpleEvent event) {
                return event.getMessage();
            }
        };
        layout.start();

        // Create a spy of the concrete appender so we can verify protected calls.
        TestSMTPAppender realAppender = new TestSMTPAppender(layout);
        TestSMTPAppender appender = Mockito.spy(realAppender);

        // Mock evaluator that always returns true.
        @SuppressWarnings("unchecked")
        EventEvaluator<SimpleEvent> evaluator = mock(EventEvaluator.class);
        when(evaluator.evaluate(any(SimpleEvent.class))).thenReturn(true);
        evaluator.start();

        // Configure the appender.
        appender.setEvaluator(evaluator);
        appender.setBufferSize(5); // small buffer, enough for the test
        appender.start(); // performs internal checks (layout, evaluator, etc.)

        // Create a logging event that should trigger sending.
        SimpleEvent event = new SimpleEvent("test message");

        // ----- act ------------------------------------------------------------
        appender.append(event);

        // ----- assert ----------------------------------------------------------
        // Verify that sendBuffer was invoked exactly once with a non‑null buffer.
        verify(appender, times(1)).sendBuffer(any(CyclicBuffer.class));

        // The internal cyclic buffer should contain the event we just appended.
        @SuppressWarnings("unchecked")
        CyclicBuffer<SimpleEvent> cb = (CyclicBuffer<SimpleEvent>) getField(appender, "cb");
        assertNotNull("CyclicBuffer should have been created", cb);
        assertEquals("CyclicBuffer should contain exactly one event", 1, cb.length());
        assertSame("The stored event should be the one we appended", event, cb.get(0));
    }

    /**
     * Helper that uses reflection to read a private field.
     */
    private static Object getField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
