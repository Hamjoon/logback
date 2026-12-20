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

        // Verify the default suffix pattern (as defined in SyslogAppenderBase).
        assertEquals("Default suffix pattern should be the line separator",
                CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // Change the suffix pattern and verify the getter reflects the change.
        String customPattern = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customPattern);
        assertEquals("Getter should return the pattern set via setSuffixPattern",
                customPattern, appender.getSuffixPattern());
    }
}
