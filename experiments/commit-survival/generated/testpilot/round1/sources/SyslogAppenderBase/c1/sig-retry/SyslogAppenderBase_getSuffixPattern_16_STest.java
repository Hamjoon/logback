package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SyslogAppenderBase#getSuffixPattern()}.
 */
public class SyslogAppenderBase_getSuffixPattern_16_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} required for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the suffix pattern behaviour.
        }

        @Override
        public String getRemoteHost() {
            // Dummy value – not used in this test.
            return "localhost";
        }

        @Override
        public int getPort() {
            // Dummy value – not used in this test.
            return 514;
        }
    }

    @Test
    public void testGetSuffixPattern() {
        // Use a real instance (not a mock) so the constructor initialises the default suffix pattern.
        SyslogAppenderBase<Object> appender = new TestSyslogAppender();

        // 1. Verify the default suffix pattern is the line separator defined by CoreConstants.
        assertEquals(
                "Default suffix pattern should be the line separator",
                CoreConstants.LINE_SEPARATOR,
                appender.getSuffixPattern()
        );

        // 2. Change the suffix pattern and verify the getter reflects the new value.
        String customSuffix = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customSuffix);
        assertEquals(
                "Getter should return the value set via setSuffixPattern",
                customSuffix,
                appender.getSuffixPattern()
        );
    }
}
