package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Fixed test for {@link SMTPAppenderBase#isSSL()}.
 *
 * The original test failed because {@code SMTPAppenderBase} is abstract and
 * requires an implementation of {@code makeNewToPatternLayout(String)}.
 * This test provides a minimal concrete subclass that implements the method
 * with a simple {@link PatternLayout} instance – sufficient for exercising the
 * SSL‑related getters and setters.
 */
public class SMTPAppenderBase_isSSL_33_SBTest {

    @Test
    public void testIsSSL() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Simple PatternLayout implementation sufficient for the test.
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // The context is required for proper initialization; the base class
                // provides a default (or a mock) context, so we reuse it.
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // By default the ssl flag should be false
        assertFalse("SSL should be false by default", appender.isSSL());

        // Enable SSL and verify
        appender.setSSL(true);
        assertTrue("SSL should be true after setSSL(true)", appender.isSSL());

        // Disable SSL again and verify
        appender.setSSL(false);
        assertFalse("SSL should be false after setSSL(false)", appender.isSSL());
    }
}
