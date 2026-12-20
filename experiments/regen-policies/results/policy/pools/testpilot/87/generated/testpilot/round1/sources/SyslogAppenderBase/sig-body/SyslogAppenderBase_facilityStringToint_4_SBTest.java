package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_SBTest {

    @Test
    public void testFacilityStringToint() {
        // Verify correct mapping for a few facilities (case‑insensitive)
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("kern"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("UsEr"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LOCAL7"));
        assertEquals(SyslogConstants.LOG_LOCAL0, SyslogAppenderBase.facilityStringToint("local0"));

        // Verify that an unknown facility string results in IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
            fail("Expected IllegalArgumentException for unknown facility string");
        } catch (IllegalArgumentException e) {
            // expected – optionally verify the message contains the supplied string
            assertTrue(e.getMessage().contains("UNKNOWN_FACILITY"));
        }
    }
}
