package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_append_2_SDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that records whether
     * {@code sendBuffer(..)} has been invoked.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        boolean sendBufferInvoked = false;

        @Override
        protected void sendBuffer(Object event) {
            // In the real implementation this would send an e‑mail.
            // For the test we only need to know that it was called.
            sendBufferInvoked = true;
        }

        /* --------------------------------------------------------------------- */
        /* The following methods are required by the abstract base class.       */
        /* They return dummy values that are sufficient for the test scenario. */
        /* --------------------------------------------------------------------- */

        @Override
        public String getSubjectStr() {
            return "TestSubject";
        }

        @Override
        public String getFrom() {
            return "test@example.com";
        }

        @Override
        public String getTo() {
            return "receiver@example.com";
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
        public Layout<Object> getLayout() {
            return new SimpleLayout();
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // The pattern is ignored for this minimal test implementation.
            return new SimpleLayout();
        }

        /**
         * Very small {@link Layout} implementation that simply returns the
         * {@code toString()} representation of the event and declares a plain‑text
         * content type. All other methods are no‑ops because the abstract
         * {@link Layout} class provides default implementations for them.
         */
        private static class SimpleLayout implements Layout<Object> {

            @Override
            public String doLayout(Object event) {
                return event == null ? "" : event.toString();
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public String getContentType() {
                // Required abstract method in newer Logback versions.
                return "text/plain";
            }
        }
    }

    @Test
    public void testAppend() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the appender, a mock evaluator that always
        // returns true, and a dummy event object.
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();

        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator.evaluate(Mockito.any())).thenReturn(true);
        appender.setEvaluator(evaluator);

        // The appender must be started before it will process events.
        appender.start();

        Object dummyEvent = new Object();

        // -----------------------------------------------------------------
        // Act – invoke the protected append method via the public wrapper
        // provided by AppenderBase (append is protected, but we are inside
        // the same package, so we can call it directly).
        // -----------------------------------------------------------------
        appender.append(dummyEvent);

        // -----------------------------------------------------------------
        // Assert – verify that sendBuffer was triggered and that the event
        // was stored in the cyclic buffer.
        // -----------------------------------------------------------------
        assertTrue("sendBuffer should have been invoked because the evaluator returned true",
                appender.sendBufferInvoked);

        // Access the protected cyclicBuffer field via reflection.
        Field cbField = SMTPAppenderBase.class.getDeclaredField("cyclicBuffer");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> cyclicBuffer = (CyclicBuffer<Object>) cbField.get(appender);

        assertNotNull("CyclicBuffer should have been initialised", cyclicBuffer);
        assertEquals("CyclicBuffer should contain exactly one event", 1, cyclicBuffer.length());
        assertSame("The stored event should be the same instance that was appended",
                dummyEvent, cyclicBuffer.get(0));
    }
}
