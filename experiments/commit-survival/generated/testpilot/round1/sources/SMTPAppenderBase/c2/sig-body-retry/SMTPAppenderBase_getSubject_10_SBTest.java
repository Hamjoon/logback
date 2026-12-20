package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getSubject()} method.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op: we are not testing email sending in this unit test.
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Use a simple PatternLayout that just stores the pattern.
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(pattern);
            layout.setContext(getContext());
            layout.start();
            return layout;
        }

        @Override
        public void start() {
            // Call the super implementation to keep the lifecycle consistent.
            super.start();
        }
    }

    @Test
    public void testGetSubject() {
        MinimalSMTPAppender appender = new MinimalSMTPAppender();

        // By default the subject should be null (no subject configured).
        assertNull("Subject should be null before it is set", appender.getSubject());

        // Set a subject and verify that getSubject returns the same value.
        String firstSubject = "Test Subject 1";
        appender.setSubject(firstSubject);
        assertEquals("Subject should match the value set via setSubject()", firstSubject, appender.getSubject());

        // Change the subject to a different value and verify again.
        String secondSubject = "Another Subject";
        appender.setSubject(secondSubject);
        assertEquals("Subject should reflect the most recent value set", secondSubject, appender.getSubject());
    }
}
