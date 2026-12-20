package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and verify the behaviour of {@code setFrom(String)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // expose the private 'from' field for verification via reflection
        public String getFrom() {
            try {
                java.lang.reflect.Field f = SMTPAppenderBase.class.getDeclaredField("from");
                f.setAccessible(true);
                return (String) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // -----------------------------------------------------------------
        // Abstract method stubs – they are not needed for this test.
        // -----------------------------------------------------------------
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public CyclicBufferTracker getCyclicBufferTracker() {
            return null;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        // The only remaining abstract method in SMTPAppenderBase
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testSetFrom() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // initially the 'from' field should be null
        assertNull("Initial from address should be null", appender.getFrom());

        // set a valid address and verify it is stored unchanged
        String address = "sender@example.com";
        appender.setFrom(address);
        assertEquals("From address should be stored exactly as supplied", address, appender.getFrom());

        // setting null should clear the field (the contract of setFrom allows null)
        appender.setFrom(null);
        assertNull("From address should be null after setting null", appender.getFrom());
    }
}
