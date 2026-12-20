package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Test that verifies the STARTTLS flag handling of {@link SMTPAppenderBase}.
 * The abstract {@code SMTPAppenderBase} requires an implementation of the
 * {@code makeNewToPatternLayout(String)} method, which is provided here with a
 * minimal {@link PatternLayout} implementation suitable for the test.
 */
public class SMTPAppenderBase_isSTARTTLS_31_SBTest {

    @Test
    public void testIsSTARTTLS() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
                // Minimal PatternLayout implementation required by the abstract class
                PatternLayout<Object> layout = new PatternLayout<>();
                layout.setPattern(pattern);
                layout.start();
                return layout;
            }
        };

        // By default the starttls flag should be false
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // Enable STARTTLS and verify the getter reflects the change
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting it", appender.isSTARTTLS());

        // Disable STARTTLS again and verify
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after resetting it", appender.isSTARTTLS());
    }
}
