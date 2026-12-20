package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getSuffixPattern()}.
 */
public class SyslogAppenderBase_getSuffixPattern_16_SBTest {

    @Test
    public void testGetSuffixPattern() {
        // Create a real‑method mock of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Verify the default suffix pattern (should be the line separator)
        assertEquals("Default suffix pattern should be the line separator",
                CoreConstants.LINE_SEPARATOR, appender.getSuffixPattern());

        // 2. Set a custom suffix pattern and verify that the getter returns it
        String customPattern = " - %msg%n";
        appender.setSuffixPattern(customPattern);
        assertEquals("Getter should return the pattern that was set via the setter",
                customPattern, appender.getSuffixPattern());
    }
}
