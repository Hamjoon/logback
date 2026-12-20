package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_isSSL_33_SBTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that implements all
     * abstract members so the class can be instantiated in the test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public String getTo() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – returning null is sufficient.
            return null;
        }
    }

    @Test
    public void testIsSSL() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SSL flag should be disabled.
        assertFalse("SSL should be disabled by default", appender.isSSL());

        // Enable SSL and verify the getter reflects the change.
        appender.setSSL(true);
        assertTrue("SSL should be enabled after setting the flag", appender.isSSL());

        // Disable SSL again and verify.
        appender.setSSL(false);
        assertFalse("SSL should be disabled after resetting the flag", appender.isSSL());
    }
}
