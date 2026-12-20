package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_SBTest {

    @Test
    public void testGetFacility() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // By default the facility string should be null (no facility set)
        assertNull("Facility should be null before it is set", appender.getFacility());

        // Set a known facility and verify that getFacility returns the same value
        String expectedFacility = "LOCAL1";
        appender.setFacility(expectedFacility);
        assertEquals("Facility should match the value that was set", expectedFacility, appender.getFacility());
    }
}
