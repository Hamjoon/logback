package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code getSuffixPattern()} and {@code setSuffixPattern()}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        /**
         * {@link SyslogAppenderBase} requires a concrete implementation of this method.
         * For the purpose of this test the actual severity is irrelevant, so we simply
         * return the INFO severity (value 6 as defined by the Syslog protocol).
         */
        @Override
        protected int getSeverityForEvent(Object event) {
            return 6; // INFO severity
        }
    }

    @Test
    public void testGetSuffixPattern() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. Verify the default suffix pattern is the line separator defined by CoreConstants.
        assertEquals("Default suffix pattern should be the line separator",
                CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // 2. Change the suffix pattern via the public setter and verify the getter reflects the change.
        String customPattern = "<CUSTOM_SUFFIX>";
        appender.setSuffixPattern(customPattern);
        assertEquals("Getter should return the pattern set via the setter",
                customPattern, appender.getSuffixPattern());
    }
}
