package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_STest {

    @Test
    public void testGetFacility() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing purposes
            }
        };

        // 1. By default the facility string should be null
        assertNull("Default facility should be null", appender.getFacility());

        // 2. After setting a facility string, getFacility must return the same value
        String facilityStr = "LOCAL0";
        appender.setFacility(facilityStr);
        assertEquals("Facility string should be returned unchanged", facilityStr, appender.getFacility());

        // 3. Setting the numeric facility must not overwrite the previously set string
        appender.setFacility(1); // e.g., LOG_USER
        assertEquals("Facility string should remain unchanged after setting an int facility",
                facilityStr, appender.getFacility());
    }
}
