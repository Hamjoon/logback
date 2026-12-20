package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_STest {

    @Test
    public void testFacilityStringToint() {
        // known facilities – verify correct numeric mapping
        assertEquals("KERN should map to 0", 0, SyslogAppenderBase.facilityStringToint("KERN"));
        // The current implementation maps USER to facility code 8
        assertEquals("USER should map to 8", 8, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals("MAIL should map to 2", 2, SyslogAppenderBase.facilityStringToint("MAIL"));
        assertEquals("LOCAL7 should map to 23", 23, SyslogAppenderBase.facilityStringToint("LOCAL7"));

        // case‑insensitivity – the method should handle mixed case strings
        assertEquals("mixed‑case LOCAL3 should map to 19", 19,
                SyslogAppenderBase.facilityStringToint("lOcAl3"));

        // unknown facility – should return the sentinel value -1
        assertEquals("UNKNOWN should map to -1", -1,
                SyslogAppenderBase.facilityStringToint("UNKNOWN"));
    }
}
