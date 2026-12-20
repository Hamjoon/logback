package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SDTest {

    /**
     * Verify the default suffix pattern and that a custom pattern set via
     * {@link SyslogAppenderBase#setSuffixPattern(String)} is returned by
     * {@link SyslogAppenderBase#getSuffixPattern()}.
     */
    @Test
    public void testGetSuffixPattern() {
        // Create a concrete instance of the abstract SyslogAppenderBase
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. The default suffix pattern should be the line separator constant
        assertEquals("Default suffix pattern should be LINE_SEPARATOR",
                CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // 2. After setting a custom suffix pattern, getSuffixPattern must return it
        String customPattern = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customPattern);
        assertEquals("Custom suffix pattern should be returned after setting it",
                customPattern, appender.getSuffixPattern());
    }

    /**
     * Minimal concrete subclass of {@link SyslogAppenderBase} required for testing.
     * The abstract methods are implemented with no‑op stubs because the test
     * focuses solely on the suffix‑pattern handling logic.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: not needed for this test
        }

        @Override
        public String getRemoteHost() {
            return null; // stub implementation
        }

        @Override
        public int getPort() {
            return 0; // stub implementation
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // No‑op severity for testing purposes
            return 0;
        }
    }
}
