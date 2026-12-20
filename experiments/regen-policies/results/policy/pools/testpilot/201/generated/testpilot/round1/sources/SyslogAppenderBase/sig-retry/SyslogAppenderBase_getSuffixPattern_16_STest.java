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
        // Create a real‑method mock of the abstract class, but make sure the constructor is executed.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(
                SyslogAppenderBase.class,
                Mockito.withSettings()
                        .useConstructor()
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS));

        // 1. Verify the default suffix pattern is the line separator.
        String defaultPattern = appender.getSuffixPattern();
        assertEquals("Default suffix pattern should be the line separator",
                CoreConstants.LINE_SEPARATOR, defaultPattern);

        // 2. Change the suffix pattern via the public setter.
        String customPattern = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(customPattern);

        // 3. Verify the getter now returns the newly set value.
        String retrievedPattern = appender.getSuffixPattern();
        assertEquals("Getter should return the pattern that was set", customPattern, retrievedPattern);
    }
}
