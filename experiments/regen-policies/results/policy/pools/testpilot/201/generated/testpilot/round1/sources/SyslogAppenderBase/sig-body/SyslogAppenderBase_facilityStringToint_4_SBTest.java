package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SyslogAppenderBase_facilityStringToint_4_SBTest {

    @Test
    public void testFacilityStringToint() {
        // valid facility strings – case‑insensitive handling
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_MAIL, SyslogAppenderBase.facilityStringToint("MaIl"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LoCaL7"));

        // invalid facility string – should throw IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("NOT_A_FACILITY");
            fail("Expected IllegalArgumentException for an unknown facility string");
        } catch (IllegalArgumentException e) {
            // verify that the exception message contains the offending string
            assertThat(e.getMessage(), Matchers.containsString("NOT_A_FACILITY"));
        }
    }
}
