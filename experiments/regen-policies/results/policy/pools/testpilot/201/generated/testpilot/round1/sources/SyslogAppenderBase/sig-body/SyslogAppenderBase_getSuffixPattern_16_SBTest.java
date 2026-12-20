package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code getSuffixPattern()} and {@code setSuffixPattern()}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        public String getFacility() {
            return "LOCAL0";
        }

        @Override
        public String getStackTracePattern() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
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
