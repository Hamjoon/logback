package ch.qos.logback.core.net;

import ch.qos.logback.core.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * to allow instantiation for testing the {@code getFrom()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for test
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for test
        }
    }

    @Test
    public void testGetFrom() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the "from" field should be null
        assertNull("Default from address should be null", appender.getFrom());

        // After setting a value, getFrom() must return the same value
        String expectedFrom = "sender@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom() should return the value set via setFrom()", expectedFrom, appender.getFrom());
    }
}
