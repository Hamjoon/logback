package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getSuffixPattern()}.
 */
public class SyslogAppenderBase_getSuffixPattern_16_STest {

    @Test
    public void testGetSuffixPattern() {
        // Create a partial mock that calls real methods for SyslogAppenderBase.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Verify the default suffix pattern is the line separator defined by CoreConstants.
        assertEquals("Default suffix pattern should be the line separator",
                CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // 2. Change the suffix pattern and verify the getter reflects the new value.
        String customSuffix = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customSuffix);
        assertEquals("Getter should return the value set via setSuffixPattern",
                customSuffix, appender.getSuffixPattern());
    }
}
