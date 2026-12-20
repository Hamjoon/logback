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
        // valid facility strings – case‑insensitive mapping
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LoCaL7"));

        // unknown facility should raise IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("INVALID_FACILITY");
            fail("Expected IllegalArgumentException for unknown facility string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("INVALID_FACILITY"));
        }
    }
}
