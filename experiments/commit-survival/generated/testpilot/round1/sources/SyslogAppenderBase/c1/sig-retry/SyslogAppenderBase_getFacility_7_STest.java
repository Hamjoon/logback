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

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity – the actual value is irrelevant for this test
                return 0;
            }
        };

        // 1. By default the facility string should be null
        assertNull("Default facility should be null", appender.getFacility());

        // 2. After setting a facility string, getFacility must return the same value
        String facilityStr = "LOCAL0";
        appender.setFacility(facilityStr);
        assertEquals("Facility string should be returned unchanged", facilityStr, appender.getFacility());

        // 3. Setting the facility again with the same value must not change it
        // (the original test tried to use an int overload that does not exist in this version)
        appender.setFacility(facilityStr);
        assertEquals("Facility string should remain unchanged after setting the same value again",
                facilityStr, appender.getFacility());
    }
}
