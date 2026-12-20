package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_STest {

    @Test
    public void testGetSuffixPattern() {
        // Minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we only need the object to exist for the test
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity (e.g., LOG_EMERG = 0)
                return 0;
            }
        };

        // 1. Verify the default suffix pattern is the line separator defined by CoreConstants
        assertEquals("Default suffix pattern should be the line separator",
                CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // 2. Set a custom suffix pattern and verify the getter returns the new value
        String customPattern = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customPattern);
        assertEquals("Getter should return the pattern that was set",
                customPattern, appender.getSuffixPattern());
    }
}
