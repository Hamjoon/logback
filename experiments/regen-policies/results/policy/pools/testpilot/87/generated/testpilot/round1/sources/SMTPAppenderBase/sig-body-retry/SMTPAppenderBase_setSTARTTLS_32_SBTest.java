package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSTARTTLS_32_SBTest {

    /**
     * Concrete subclass of {@link SMTPAppenderBase} so that we can instantiate it.
     * The generic type is {@link Object} because the test does not depend on any
     * specific logging event type.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubjectStr(Object event) {
            // Simple deterministic subject – not used in this test.
            return "subject";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the STARTTLS flag.
        }

        /**
         * The abstract method required by {@link SMTPAppenderBase}.  For the
         * purpose of this test we can return a minimal {@link PatternLayout}
         * that simply uses the supplied pattern.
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
         * Some Logback versions also declare this method as abstract.  Providing
         * an implementation makes the test robust across versions.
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
    public void testSetSTARTTLS() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Default value should be false (as per Logback's implementation)
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // Set to true and verify
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting to true", appender.isSTARTTLS());

        // Set back to false and verify again
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after setting to false", appender.isSTARTTLS());
    }
}
