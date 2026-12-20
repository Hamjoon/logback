package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SDTest {

    @Test
    public void testGetSMTPHost() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Simple stub implementation sufficient for the test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                return layout;
            }
        };

        // Verify the default SMTP host (logback defaults to "localhost")
        assertEquals("localhost", appender.getSMTPHost());

        // Change the SMTP host and verify the getter reflects the new value
        String customHost = "mail.example.com";
        appender.setSMTPHost(customHost);
        assertEquals(customHost, appender.getSMTPHost());
    }
}
