package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSessionViaJNDI_43_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // no‑op for test
        }

        // Required abstract method from SMTPAppenderBase
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we can safely return null.
            // The method is not used by the isSessionViaJNDI logic.
            return null;
        }
    }

    @Test
    public void testIsSessionViaJNDI() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify default (should be false)
        assertFalse("Default sessionViaJNDI should be false", appender.isSessionViaJNDI());

        // Set to true and verify
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setter", appender.isSessionViaJNDI());

        // Set back to false and verify
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setter", appender.isSessionViaJNDI());
    }
}
