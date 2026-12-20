package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code getSuffixPattern()}.
     */
    private static class MinimalSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected String buildHeader(Object event) {
            // No header needed for this test.
            return "";
        }

        @Override
        protected int getSeverityForEvent(Object event) {
            // Return a dummy severity; the actual value is irrelevant for this test.
            return 0;
        }
    }

    @Test
    public void testGetSuffixPattern() {
        MinimalSyslogAppender appender = new MinimalSyslogAppender();

        // 1. Verify the default suffix pattern is the line separator defined by Logback.
        String defaultPattern = appender.getSuffixPattern();
        assertEquals("Default suffix pattern should be the line separator",
                CoreConstants.LINE_SEPARATOR, defaultPattern);

        // 2. Change the suffix pattern via the public setter and verify the getter reflects the change.
        String customPattern = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customPattern);
        assertEquals("Getter should return the pattern set via the setter",
                customPattern, appender.getSuffixPattern());
    }
}
