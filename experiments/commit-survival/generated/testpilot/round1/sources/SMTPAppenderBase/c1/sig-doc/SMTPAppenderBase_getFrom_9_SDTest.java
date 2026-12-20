package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SDTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase to allow instantiation.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }
    }

    @Test
    public void testGetFrom() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the 'from' field should be null.
        assertNull("Default from address should be null", appender.getFrom());

        // Set a specific from address and verify that getFrom() returns it.
        String expectedFrom = "test@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom() should return the value set via setFrom()", expectedFrom, appender.getFrom());
    }
}
