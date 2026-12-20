package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setSuffixPattern(String)}.
 */
public class SyslogAppenderBase_setSuffixPattern_17_STest {

    // Minimal concrete implementation of the abstract SyslogAppenderBase
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        protected void append(Object eventObject) { /* no‑op */ }

        // Required abstract method implementation
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., INFO = 6) – the actual value is irrelevant for this test
            return 6;
        }
    }

    @Test
    public void testSetSuffixPattern() throws Exception {
        DummySyslogAppender appender = new DummySyslogAppender();

        // Verify the default suffix pattern is the line separator defined by CoreConstants
        Field suffixField = SyslogAppenderBase.class.getDeclaredField("suffixPattern");
        suffixField.setAccessible(true);
        String defaultSuffix = (String) suffixField.get(appender);
        assertEquals("Default suffix pattern should be CoreConstants.LINE_SEPARATOR",
                CoreConstants.LINE_SEPARATOR, defaultSuffix);

        // Change the suffix pattern
        String newPattern = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(newPattern);

        // Verify that the internal field has been updated
        String updatedSuffix = (String) suffixField.get(appender);
        assertEquals("Suffix pattern should be updated to the value passed to setSuffixPattern",
                newPattern, updatedSuffix);
    }
}
