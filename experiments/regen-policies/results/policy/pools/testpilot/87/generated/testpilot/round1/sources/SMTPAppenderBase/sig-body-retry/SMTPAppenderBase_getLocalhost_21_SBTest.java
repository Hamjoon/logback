package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getLocalhost_21_SBTest {

    @Test
    public void testGetLocalhost() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Minimal implementation sufficient for the test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                layout.start();
                return layout;
            }
        };

        // By default the localhost field should be null
        assertNull("Expected default localhost to be null", appender.getLocalhost());

        // Set a custom localhost value and verify the getter returns it
        String expectedHost = "mail.example.com";
        appender.setLocalhost(expectedHost);
        assertEquals("Getter should return the value set via setLocalhost", expectedHost, appender.getLocalhost());
    }
}
