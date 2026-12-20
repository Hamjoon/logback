package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and test the {@code getSubject()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null;
        }

        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            return null;
        }

        @Override
        protected CyclicBufferTracker<Object> makeCyclicBufferTracker() {
            return null;
        }

        /**
         * Required abstract method in {@link SMTPAppenderBase}. For the purpose
         * of this test we simply return {@code null} because the layout is not
         * used.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testGetSubject() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify default is null
        assertNull("Subject should be null before being set", appender.getSubject());

        // Set a subject and verify the getter returns the same value
        String expectedSubject = "Test Email Subject";
        appender.setSubject(expectedSubject);
        assertEquals("Getter should return the value set via setSubject()", expectedSubject, appender.getSubject());
    }
}
