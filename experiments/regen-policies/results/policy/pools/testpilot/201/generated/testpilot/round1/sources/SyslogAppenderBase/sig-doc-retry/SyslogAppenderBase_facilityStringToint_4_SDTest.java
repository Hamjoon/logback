package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_SDTest {

    @Test
    public void testFacilityStringToint() {
        // known facilities – verify correct numeric mapping (facility * 8)
        assertEquals(0,   SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(8,   SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals(16,  SyslogAppenderBase.facilityStringToint("MAIL"));
        assertEquals(24,  SyslogAppenderBase.facilityStringToint("DAEMON"));
        assertEquals(32,  SyslogAppenderBase.facilityStringToint("AUTH"));
        assertEquals(40,  SyslogAppenderBase.facilityStringToint("SYSLOG"));
        assertEquals(48,  SyslogAppenderBase.facilityStringToint("LPR"));
        assertEquals(56,  SyslogAppenderBase.facilityStringToint("NEWS"));
        assertEquals(64,  SyslogAppenderBase.facilityStringToint("UUCP"));
        assertEquals(72,  SyslogAppenderBase.facilityStringToint("CRON"));
        assertEquals(80,  SyslogAppenderBase.facilityStringToint("AUTHPRIV"));
        assertEquals(88,  SyslogAppenderBase.facilityStringToint("FTP"));
        assertEquals(96,  SyslogAppenderBase.facilityStringToint("NTP"));
        assertEquals(104, SyslogAppenderBase.facilityStringToint("AUDIT"));
        assertEquals(112, SyslogAppenderBase.facilityStringToint("ALERT"));
        assertEquals(120, SyslogAppenderBase.facilityStringToint("CLOCK"));
        assertEquals(128, SyslogAppenderBase.facilityStringToint("LOCAL0"));
        assertEquals(184, SyslogAppenderBase.facilityStringToint("LOCAL7"));

        // case‑insensitivity (the implementation treats the input case‑insensitively)
        assertEquals(8,   SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(128, SyslogAppenderBase.facilityStringToint("local0"));

        // unknown facility – should throw IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
            fail("Expected IllegalArgumentException for unknown facility");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // null input – should also throw IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint(null);
            fail("Expected IllegalArgumentException for null facility");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
