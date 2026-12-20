package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Fixed test for {@link SMTPAppenderBase#getSubject()}.
 *
 * The original test failed because {@link SMTPAppenderBase} declares abstract
 * methods that were not implemented in the minimal concrete subclass used for
 * the test.  This version provides simple implementations of those methods so
 * that the subclass can be instantiated.
 */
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

        /**
         * The base class requires a concrete {@code PatternLayout} for the
         * “to” address.  For the purposes of this test we can return a very
         * simple layout that just stores the pattern.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.setContext(getContext());
            layout.start();
            return layout;
        }

        /**
         * The base class also requires a concrete {@code PatternLayout} for the
         * “from” address.  The implementation mirrors {@code makeNewToPatternLayout}.
         */
        @Override
        protected PatternLayout makeNewFromPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.setContext(getContext());
            layout.start();
            return layout;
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
