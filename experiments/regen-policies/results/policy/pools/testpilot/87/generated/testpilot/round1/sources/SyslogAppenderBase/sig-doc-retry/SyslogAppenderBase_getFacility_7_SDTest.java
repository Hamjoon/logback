package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SyslogAppenderBase#getFacility()}.
 */
public class SyslogAppenderBase_getFacility_7_SDTest {

    /**
     * Verifies that the default facility is {@code USER} and that
     * {@link SyslogAppenderBase#setFacility(String)} correctly changes the
     * facility such that {@link SyslogAppenderBase#getFacility()} returns the
     * expected string representation.
     */
    @Test
    public void testGetFacility() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase.
        SyslogAppenderBase<String> appender = new SyslogAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op – we only need the facility handling logic.
            }

            @Override
            protected int getSeverityForEvent(String eventObject) {
                // Return a dummy severity; the value is irrelevant for this test.
                return 0;
            }
        };

        // 1. Default facility should be USER.
        assertEquals("Default facility should be USER", "USER", appender.getFacility());

        // 2. Change facility to LOCAL0 and verify.
        appender.setFacility("LOCAL0");
        assertEquals("Facility after setFacility(\"LOCAL0\") should be LOCAL0", "LOCAL0", appender.getFacility());

        // 3. Verify case‑insensitivity – set using lower‑case and expect upper‑case result.
        appender.setFacility("local1");
        assertEquals("Facility after setFacility(\"local1\") should be LOCAL1", "LOCAL1", appender.getFacility());
    }
}
