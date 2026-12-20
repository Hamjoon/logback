package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SDTest {

    @Test
    public void testGetSuffixPattern() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a default severity (e.g., INFO = 6) for testing purposes
                return 6;
            }
        };

        // 1. Verify the default suffix pattern (should be the line separator)
        assertEquals("Default suffix pattern should be the line separator",
                CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // 2. Set a custom suffix pattern and verify that getSuffixPattern returns it
        String customPattern = "%msg%n";
        appender.setSuffixPattern(customPattern);
        assertEquals("Custom suffix pattern should be returned after setting it",
                customPattern, appender.getSuffixPattern());
    }
}
