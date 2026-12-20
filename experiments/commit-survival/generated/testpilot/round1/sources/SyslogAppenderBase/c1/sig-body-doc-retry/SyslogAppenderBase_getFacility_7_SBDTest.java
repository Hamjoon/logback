package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_SBDTest {

    @Test
    public void testGetFacility() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the instance to test getFacility()
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // no‑op implementation – severity is irrelevant for this test
                return 0;
            }
        };

        // The facility should be null before any explicit configuration
        assertNull("Facility should be null before it is set", appender.getFacility());

        // Set a valid facility and verify that getFacility() returns the same value
        String expectedFacility = "LOCAL0";
        appender.setFacility(expectedFacility);
        assertEquals("getFacility() should return the value set via setFacility()", 
                     expectedFacility, appender.getFacility());

        // Change the facility again to ensure the getter reflects the latest value
        String anotherFacility = "LOCAL7";
        appender.setFacility(anotherFacility);
        assertEquals("getFacility() should reflect the most recent facility value", 
                     anotherFacility, appender.getFacility());
    }
}
