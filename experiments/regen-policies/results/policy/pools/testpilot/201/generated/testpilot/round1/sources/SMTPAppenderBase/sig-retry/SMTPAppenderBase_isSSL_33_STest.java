package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Test class for {@link SMTPAppenderBase#isSSL()}.
 *
 * The original test failed because {@link SMTPAppenderBase} is abstract and
 * requires concrete implementations of the {@code makeNewToPatternLayout} and
 * {@code makeNewFromPatternLayout} methods.  This test provides a minimal
 * concrete subclass that implements those methods with simple {@link PatternLayout}
 * instances.
 */
public class SMTPAppenderBase_isSSL_33_STest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * so that we can instantiate it for testing the SSL flag behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the SSL flag behaviour.
        }

        @Override
        protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(pattern);
            layout.setContext(getContext());
            layout.start();
            return layout;
        }

        @Override
        protected PatternLayout<Object> makeNewFromPatternLayout(String pattern) {
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(pattern);
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testIsSSL() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SSL flag should be false.
        assertFalse("SSL should be disabled by default", appender.isSSL());

        // Enable SSL and verify the getter reflects the change.
        appender.setSSL(true);
        assertTrue("SSL should be enabled after setSSL(true)", appender.isSSL());

        // Disable SSL again and verify.
        appender.setSSL(false);
        assertFalse("SSL should be disabled after setSSL(false)", appender.isSSL());
    }
}
