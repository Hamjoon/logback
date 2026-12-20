package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getSuffixPattern()}.
 */
public class SyslogAppenderBase_getSuffixPattern_16_SBDTest {

    @Test
    public void testGetSuffixPattern() {
        // Create a mock that calls real methods for non‑abstract members.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>)
                Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the suffix pattern is null (no explicit suffix set).
        assertNull("Default suffix pattern should be null before any configuration",
                appender.getSuffixPattern());

        // Set a custom suffix pattern and verify the getter reflects the change.
        String customPattern = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customPattern);
        assertEquals("Getter should return the pattern set via setSuffixPattern",
                customPattern, appender.getSuffixPattern());

        // If we set it to the line separator, getter should return that value.
        appender.setSuffixPattern(CoreConstants.LINE_SEPARATOR);
        assertEquals("Getter should return the line separator when set explicitly",
                CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());
    }
}
