package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_SDTest {

    @Test
    public void testFacilityStringToint() {
        // Known facilities – verify correct integer values (facility << 3)
        assertEquals(0, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(1 << 3, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals(2 << 3, SyslogAppenderBase.facilityStringToint("MAIL"));
        assertEquals(3 << 3, SyslogAppenderBase.facilityStringToint("daemon")); // case‑insensitive
        assertEquals(4 << 3, SyslogAppenderBase.facilityStringToint("AUTH"));
        assertEquals(5 << 3, SyslogAppenderBase.facilityStringToint("SYSLOG"));
        assertEquals(23 << 3, SyslogAppenderBase.facilityStringToint("LOCAL7"));

        // Illegal facility string should raise IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
            fail("Expected IllegalArgumentException for unknown facility string");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
