package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SDTest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code getSuffixPattern()}.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public String getSyslogHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        public int getFacility() {
            // Facility is not relevant for this test; return a dummy value.
            return 1;
        }

        @Override
        public Severity getSeverityForEvent(Object eventObject) {
            // Return a default severity; the actual value is irrelevant for this test.
            return Severity.INFO;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing actual logging behaviour.
        }
    }

    @Test
    public void testGetSuffixPattern() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // By default the suffix pattern should be the line separator constant.
        assertEquals("Default suffix pattern should be CoreConstants.LINE_SEPARATOR",
                CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // Setting a custom suffix pattern must be reflected by the getter.
        String customPattern = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customPattern);
        assertEquals("Custom suffix pattern should be returned by getter",
                customPattern, appender.getSuffixPattern());

        // Setting the suffix pattern to null should revert to the default.
        appender.setSuffixPattern(null);
        assertEquals("Null suffix pattern should fall back to default",
                CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());
    }
}
