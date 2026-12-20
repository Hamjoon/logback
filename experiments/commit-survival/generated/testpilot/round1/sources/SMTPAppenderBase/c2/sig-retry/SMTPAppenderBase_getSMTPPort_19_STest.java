package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Test for {@link SMTPAppenderBase#getSMTPPort()} and {@link SMTPAppenderBase#setSMTPPort(int)}.
 *
 * The abstract {@code SMTPAppenderBase} requires a few methods to be implemented.
 * For the purpose of this test we provide minimal (no‑op) implementations that are
 * sufficient to instantiate the class and exercise the port getters/setters.
 */
public class SMTPAppenderBase_getSMTPPort_19_STest {

    @Test
    public void testGetSMTPPort() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object event) {
                // Simple implementation sufficient for the test
                return "test-subject";
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // No‑op implementation – the layout is never used in this test
                return null;
            }

            @Override
            protected PatternLayout makeNewFromPatternLayout(String pattern) {
                // No‑op implementation – the layout is never used in this test
                return null;
            }
        };

        // Verify the default SMTP port (Logback's default is 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // Change the port using the public setter and verify the getter reflects the change
        int customPort = 587;
        appender.setSMTPPort(customPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort()", customPort, appender.getSMTPPort());
    }
}
