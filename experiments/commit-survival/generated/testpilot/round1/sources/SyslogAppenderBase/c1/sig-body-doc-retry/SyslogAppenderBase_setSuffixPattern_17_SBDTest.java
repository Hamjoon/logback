package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSuffixPattern_17_SBDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the {@code setSuffixPattern} method.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public String getFacility() {
            return "LOCAL0";
        }

        @Override
        public String getSyslogHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected Severity getSeverityForEvent(Object eventObject) {
            // For the purpose of this test any severity is fine.
            return Severity.INFO;
        }
    }

    @Test
    public void testSetSuffixPattern() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // Verify the default is null (or CoreConstants.EMPTY_STRING depending on implementation)
        assertNull("Initial suffixPattern should be null", appender.getSuffixPattern());

        // Set a custom suffix pattern
        String pattern = "%thread %msg%n";
        appender.setSuffixPattern(pattern);

        // The getter should now return the exact string we set
        assertEquals("Suffix pattern should be stored unchanged", pattern, appender.getSuffixPattern());

        // Changing the pattern again should overwrite the previous value
        String newPattern = "%logger - %msg";
        appender.setSuffixPattern(newPattern);
        assertEquals("Suffix pattern should be updated to the new value", newPattern, appender.getSuffixPattern());
    }
}
