package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_SDTest {

    @Test
    public void testFacilityStringToint() {
        // known facilities – verify correct numeric mapping
        assertEquals(0, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(1, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals(2, SyslogAppenderBase.facilityStringToint("MAIL"));
        assertEquals(3, SyslogAppenderBase.facilityStringToint("DAEMON"));
        assertEquals(4, SyslogAppenderBase.facilityStringToint("AUTH"));
        assertEquals(5, SyslogAppenderBase.facilityStringToint("SYSLOG"));
        assertEquals(6, SyslogAppenderBase.facilityStringToint("LPR"));
        assertEquals(7, SyslogAppenderBase.facilityStringToint("NEWS"));
        assertEquals(8, SyslogAppenderBase.facilityStringToint("UUCP"));
        assertEquals(9, SyslogAppenderBase.facilityStringToint("CRON"));
        assertEquals(10, SyslogAppenderBase.facilityStringToint("AUTHPRIV"));
        assertEquals(11, SyslogAppenderBase.facilityStringToint("FTP"));
        assertEquals(12, SyslogAppenderBase.facilityStringToint("NTP"));
        assertEquals(13, SyslogAppenderBase.facilityStringToint("AUDIT"));
        assertEquals(14, SyslogAppenderBase.facilityStringToint("ALERT"));
        assertEquals(15, SyslogAppenderBase.facilityStringToint("CLOCK"));
        assertEquals(16, SyslogAppenderBase.facilityStringToint("LOCAL0"));
        assertEquals(23, SyslogAppenderBase.facilityStringToint("LOCAL7"));

        // case‑insensitivity (the implementation treats the input case‑insensitively)
        assertEquals(1, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(16, SyslogAppenderBase.facilityStringToint("local0"));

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
