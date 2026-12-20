package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_SDTest {

    @Test
    public void testSetFacility() {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }
        };

        // 1. Verify that a valid facility string (case‑insensitive) is accepted
        appender.setFacility("local3");
        assertEquals("Facility should be set to LOCAL3 (case‑insensitive)",
                SyslogConstants.FACILITY_LOCAL3, appender.facility);

        // 2. Verify another valid facility, using upper‑case input
        appender.setFacility("KERN");
        assertEquals("Facility should be set to KERN",
                SyslogConstants.FACILITY_KERN, appender.facility);

        // 3. Verify that an unknown facility string results in IllegalArgumentException
        try {
            appender.setFacility("unknown-facility");
            fail("Expected IllegalArgumentException for an invalid facility string");
        } catch (IllegalArgumentException e) {
            // expected – optionally verify the message contains the offending value
            assertTrue(e.getMessage().contains("unknown-facility"));
        }
    }
}
