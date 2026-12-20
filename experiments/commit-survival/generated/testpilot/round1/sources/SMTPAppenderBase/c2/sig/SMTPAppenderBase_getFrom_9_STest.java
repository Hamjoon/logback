package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String makeSubject(Object event) {
            return "dummy-subject";
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb, String subject) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetFrom() {
        DummySMTPAppender appender = new DummySMTPAppender();

        // By default the 'from' address should be null
        assertNull("Expected default from address to be null", appender.getFrom());

        // Set a from address and verify that getFrom returns the same value
        String expectedFrom = "sender@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom should return the value set via setFrom", expectedFrom, appender.getFrom());
    }
}
