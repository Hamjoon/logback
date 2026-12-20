package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SDTest {

    @Test
    public void testGetSMTPHost() {
        // Create an anonymous concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Minimal implementation sufficient for the test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // Verify the default SMTP host (fallback to the value used by Logback)
        // CoreConstants.DEFAULT_HOST may not be present in all versions, so we use the literal expected value.
        assertEquals("localhost", appender.getSMTPHost());

        // Change the SMTP host and verify that the getter reflects the new value
        String customHost = "mail.example.com";
        appender.setSMTPHost(customHost);
        assertEquals(customHost, appender.getSMTPHost());
    }
}
