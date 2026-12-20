package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.classic.PatternLayout;

/**
 * Fixed test for {@link SMTPAppenderBase#getSMTPPort()}.
 * The abstract method {@code makeNewToPatternLayout(String)} is now implemented
 * in the anonymous subclass so the test can instantiate the appender.
 */
public class SMTPAppenderBase_getSMTPPort_19_SBTest {

    @Test
    public void testGetSMTPPort() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we only need the object to be instantiated
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Provide a simple PatternLayout implementation required by the abstract class.
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // The context is needed for the layout to start correctly.
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // Verify the default port (Logback defaults to 25, but we only assert that the getter works)
        int defaultPort = appender.getSMTPPort();
        assertTrue("Default SMTP port should be a positive integer", defaultPort > 0);

        // Change the SMTP port using the public setter
        int customPort = 587;
        appender.setSMTPPort(customPort);

        // The getter should now return the value we set
        assertEquals("getSMTPPort() should return the value set via setSMTPPort()",
                     customPort, appender.getSMTPPort());
    }
}
