package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSuffixPattern_16_SBDTest {

    /**
     * Verify that {@link SyslogAppenderBase#getSuffixPattern()} returns the
     * value previously set via {@link SyslogAppenderBase#setSuffixPattern(String)}.
     * The test also checks the default (unset) state.
     */
    @Test
    public void testGetSuffixPattern() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes
            }

            @Override
            protected int getSeverityForEvent(Object event) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // 1. Default state – suffixPattern should be null
        assertNull("Suffix pattern should be null before any call to setSuffixPattern()", appender.getSuffixPattern());

        // 2. Set a non‑null pattern and verify retrieval
        String pattern = "%msg%n";
        appender.setSuffixPattern(pattern);
        assertEquals("Suffix pattern should match the value set via setSuffixPattern()", pattern, appender.getSuffixPattern());

        // 3. Reset to null and verify again
        appender.setSuffixPattern(null);
        assertNull("Suffix pattern should be null after resetting with setSuffixPattern(null)", appender.getSuffixPattern());
    }
}
