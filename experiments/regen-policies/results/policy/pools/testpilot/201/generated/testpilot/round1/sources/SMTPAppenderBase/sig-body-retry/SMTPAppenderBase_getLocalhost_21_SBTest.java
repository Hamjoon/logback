package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Test for {@link SMTPAppenderBase#getLocalhost()} and {@link SMTPAppenderBase#setLocalhost(String)}.
 *
 * The original test failed because {@code SMTPAppenderBase} is abstract and requires an
 * implementation of {@code makeNewToPatternLayout(String)}.  The anonymous subclass now
 * provides a minimal concrete implementation that creates a {@link PatternLayout}
 * with the supplied pattern, sets the appender's context and starts it.  This is sufficient
 * for the purpose of exercising the getter/setter logic.
 */
public class SMTPAppenderBase_getLocalhost_21_SBTest {

    @Test
    public void testGetLocalhost() {
        // Create a concrete instance of the abstract SMTPAppenderBase via an anonymous subclass
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Minimal viable implementation required by the abstract base class.
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // The context is provided by AppenderBase; we forward it to the layout.
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // By default, localhost should be null (no value has been set)
        assertNull("Expected localhost to be null before any setter call", appender.getLocalhost());

        // Set a specific localhost value and verify that the getter returns it
        String expectedHost = "myhost.example.com";
        appender.setLocalhost(expectedHost);
        assertEquals("Getter should return the value set via setLocalhost()", expectedHost, appender.getLocalhost());
    }
}
