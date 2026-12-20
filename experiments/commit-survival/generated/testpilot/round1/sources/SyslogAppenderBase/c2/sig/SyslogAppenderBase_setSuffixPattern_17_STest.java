package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#setSuffixPattern(String)}.
 */
public class SyslogAppenderBase_setSuffixPattern_17_STest {

    @Test
    public void testSetSuffixPattern() {
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        // CALLS_REAL_METHODS makes concrete methods (like setSuffixPattern) execute
        // while abstract methods are left as no‑ops.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify that a normal pattern is stored correctly.
        String pattern = "%msg%n";
        appender.setSuffixPattern(pattern);
        assertEquals("The suffix pattern should be stored unchanged", pattern, appender.getSuffixPattern());

        // Verify that setting a different pattern overwrites the previous value.
        String anotherPattern = "CUSTOM_SUFFIX";
        appender.setSuffixPattern(anotherPattern);
        assertEquals("The suffix pattern should be updated to the new value", anotherPattern, appender.getSuffixPattern());

        // Verify that setting null clears the suffix pattern (the implementation
        // of SyslogAppenderBase treats null as a valid value).
        appender.setSuffixPattern(null);
        assertNull("The suffix pattern should be null after setting null", appender.getSuffixPattern());
    }
}
