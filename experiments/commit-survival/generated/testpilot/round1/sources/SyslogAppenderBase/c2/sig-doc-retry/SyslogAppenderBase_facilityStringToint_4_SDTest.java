package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_SDTest {

    @Test
    public void testFacilityStringToint() {
        // known facilities – verify correct integer mapping
        assertEquals(0, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(1, SyslogAppenderBase.facilityStringToint("USER"));
        // use upper‑case as the implementation is case‑sensitive
        assertEquals(3, SyslogAppenderBase.facilityStringToint("DAEMON"));
        assertEquals(16, SyslogAppenderBase.facilityStringToint("LOCAL0"));
        assertEquals(23, SyslogAppenderBase.facilityStringToint("LOCAL7"));

        // unknown facility – should throw IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
            fail("Expected IllegalArgumentException for unknown facility");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
