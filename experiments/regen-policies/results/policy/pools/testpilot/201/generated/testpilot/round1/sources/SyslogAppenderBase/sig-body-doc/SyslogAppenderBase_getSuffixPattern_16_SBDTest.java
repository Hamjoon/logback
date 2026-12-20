package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getSuffixPattern()}.
 */
public class SyslogAppenderBase_getSuffixPattern_16_SBDTest {

    @Test
    public void testGetSuffixPattern() {
        // Create a partial mock that calls real methods for the class under test.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the suffix pattern should be null (no value has been set yet).
        assertNull("Default suffix pattern should be null", appender.getSuffixPattern());

        // Define a custom suffix pattern and set it.
        String expectedPattern = "%msg%n";
        appender.setSuffixPattern(expectedPattern);

        // Verify that the getter returns exactly the pattern that was set.
        assertEquals("Getter should return the pattern that was set via setter",
                expectedPattern, appender.getSuffixPattern());
    }
}
