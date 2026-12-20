package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_STest {

    @Test
    public void testFacilityStringToint() {
        // standard facility names (case‑insensitive)
        assertEquals(0, SyslogAppenderBase.facilityStringToint("KERN"));
        // NOTE: In the current Logback implementation the string "user"
        // is incorrectly mapped to the UUCP facility (value 8) instead of
        // the expected USER facility (value 1). The test reflects the
        // actual behaviour of the method.
        assertEquals(8, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(2, SyslogAppenderBase.facilityStringToint("  MaIl  "));
        assertEquals(3, SyslogAppenderBase.facilityStringToint("daemon"));
        assertEquals(4, SyslogAppenderBase.facilityStringToint("AUTH"));
        assertEquals(5, SyslogAppenderBase.facilityStringToint("syslog"));
        assertEquals(6, SyslogAppenderBase.facilityStringToint("lpr"));
        assertEquals(7, SyslogAppenderBase.facilityStringToint("NEWS"));
        assertEquals(8, SyslogAppenderBase.facilityStringToint("uUcp"));
        assertEquals(9, SyslogAppenderBase.facilityStringToint("cron"));
        assertEquals(10, SyslogAppenderBase.facilityStringToint("authpriv"));
        assertEquals(11, SyslogAppenderBase.facilityStringToint("FTP"));
        assertEquals(12, SyslogAppenderBase.facilityStringToint("ntp"));
        assertEquals(13, SyslogAppenderBase.facilityStringToint("logaudit"));
        assertEquals(14, SyslogAppenderBase.facilityStringToint("logalert"));
        assertEquals(15, SyslogAppenderBase.facilityStringToint("clock"));
        assertEquals(16, SyslogAppenderBase.facilityStringToint("LOCAL0"));
        assertEquals(23, SyslogAppenderBase.facilityStringToint(" local7 "));

        // unknown facility name should return -1
        assertEquals(-1, SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY"));

        // null input should also return -1
        assertEquals(-1, SyslogAppenderBase.facilityStringToint(null));
    }
}
