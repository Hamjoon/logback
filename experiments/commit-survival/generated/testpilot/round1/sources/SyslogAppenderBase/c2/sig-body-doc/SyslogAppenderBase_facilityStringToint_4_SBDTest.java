package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SyslogAppenderBase_facilityStringToint_4_SBDTest {

    @Test
    public void testFacilityStringToint() {
        // Verify correct mapping for a few representative facilities
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("kern")); // case‑insensitive
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals(SyslogConstants.LOG_DAEMON, SyslogAppenderBase.facilityStringToint("DaEmOn"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LOCAL7"));

        // Verify that an unknown facility string results in IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("NOT_A_FACILITY");
            fail("Expected IllegalArgumentException for an unknown facility string");
        } catch (IllegalArgumentException e) {
            // The exception message should contain the offending string
            assertThat(e.getMessage(), Matchers.containsString("NOT_A_FACILITY"));
        }
    }
}
