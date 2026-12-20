package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getSubject()}.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            // No‑op for the test
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for the test
        }
    }

    @Test
    public void testGetSubject() {
        MinimalSMTPAppender appender = new MinimalSMTPAppender();

        // By default the subject should be null (no value has been set)
        assertNull("Subject should be null before any setter call", appender.getSubject());

        // Set a subject and verify that getSubject returns the same value
        String expectedSubject = "Test Email Subject";
        appender.setSubject(expectedSubject);
        assertEquals("Subject should match the value set via setSubject()", expectedSubject, appender.getSubject());

        // Change the subject to another value and verify again
        String anotherSubject = "Another Subject";
        appender.setSubject(anotherSubject);
        assertEquals("Subject should reflect the most recent setSubject() call", anotherSubject, appender.getSubject());
    }
}
