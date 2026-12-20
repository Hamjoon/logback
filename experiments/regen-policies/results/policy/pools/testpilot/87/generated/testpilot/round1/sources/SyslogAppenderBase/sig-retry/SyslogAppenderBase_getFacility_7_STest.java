package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_STest {

    // Minimal concrete implementation of the abstract SyslogAppenderBase
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity for testing purposes
            return 0;
        }
    }

    @Test
    public void testGetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // By default the facility string should be null (no facility set)
        assertNull("Facility should be null before any configuration", appender.getFacility());

        // Set a valid facility and verify that getFacility returns the same string
        String facilityName = "LOCAL0";
        appender.setFacility(facilityName);
        assertEquals("Facility should match the value set via setFacility()", facilityName, appender.getFacility());

        // Change the facility to another valid value and verify again
        facilityName = "USER";
        appender.setFacility(facilityName);
        assertEquals("Facility should reflect the most recent set value", facilityName, appender.getFacility());
    }
}
