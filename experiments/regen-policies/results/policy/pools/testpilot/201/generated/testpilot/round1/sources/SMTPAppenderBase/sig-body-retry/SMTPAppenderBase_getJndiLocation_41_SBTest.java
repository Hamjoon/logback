package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getJndiLocation_41_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getJndiLocation()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing the actual appending behaviour.
        }

        // The abstract method in {@code SMTPAppenderBase} declares
        // {@code throws MessagingException}, but an overriding method may
        // omit the throws clause, so we can provide a no‑op implementation
        // without importing {@code javax.mail}.
        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op: sending is irrelevant for this test.
        }

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Returning {@code null} is acceptable because the test never starts the appender.
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Stub implementation – not needed for the JNDI test.
            return null;
        }
    }

    @Test
    public void testGetJndiLocation() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the JNDI location should be {@code null}.
        assertNull("Expected default JNDI location to be null", appender.getJndiLocation());

        // Set a specific JNDI location and verify the getter returns the same value.
        String expectedLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(expectedLocation);
        assertEquals("Getter should return the value set via setter",
                expectedLocation, appender.getJndiLocation());
    }
}
