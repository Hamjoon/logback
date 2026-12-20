package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_STest {

    @Test
    public void testFacilityStringToint() {
        // known facilities – verify correct numeric codes (facility value shifted left by 3 bits)
        assertEquals("KERN should map to 0", 0, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals("USER should map to 8", 8, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals("MAIL should map to 16", 16, SyslogAppenderBase.facilityStringToint("MAIL"));
        assertEquals("DAEMON should map to 24", 24, SyslogAppenderBase.facilityStringToint("DAEMON"));
        assertEquals("LOCAL7 should map to 184", 184, SyslogAppenderBase.facilityStringToint("LOCAL7"));

        // case‑insensitivity
        assertEquals("lower‑case daemon should map to 24", 24,
                SyslogAppenderBase.facilityStringToint("daemon"));
        assertEquals("mixed case Local0 should map to 128", 128,
                SyslogAppenderBase.facilityStringToint("LoCaL0"));

        // unknown facility – should return -1
        assertEquals("unknown facility should return -1", -1,
                SyslogAppenderBase.facilityStringToint("UNKNOWN"));
        assertEquals("null input should return -1", -1,
                SyslogAppenderBase.facilityStringToint(null));
    }
}
