package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.classic.PatternLayout;

/**
 * Fixed test for {@link SMTPAppenderBase#getSMTPPort()}.
 *
 * The original test failed because {@link SMTPAppenderBase} has another
 * abstract method {@code makeNewToPatternLayout(String)} that must be
 * implemented in the concrete subclass used for testing.
 */
public class SMTPAppenderBase_getSMTPPort_19_SBTest {

    @Test
    public void testGetSMTPPort() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing purposes
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Provide a simple PatternLayout implementation sufficient for the test.
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // In a real environment the layout would need a context; for this unit test
                // we can start it directly.
                layout.start();
                return layout;
            }
        };

        // Verify the default SMTP port (Logback defaults to 25)
        int defaultPort = appender.getSMTPPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the SMTP port using the public setter and verify the getter reflects the change
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort()", customPort, appender.getSMTPPort());
    }
}
