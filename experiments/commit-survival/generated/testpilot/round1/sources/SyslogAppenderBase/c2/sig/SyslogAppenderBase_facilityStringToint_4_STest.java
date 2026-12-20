package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_STest {

    @Test
    public void testFacilityStringToint() {
        // standard facility names (case‑insensitive)
        assertEquals(1, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals(1, SyslogAppenderBase.facilityStringToint("user"));

        // numeric facility string should be parsed directly
        assertEquals(5, SyslogAppenderBase.facilityStringToint("5"));

        // unknown facility name should yield the sentinel value -1
        assertEquals(-1, SyslogAppenderBase.facilityStringToint("UNKNOWN"));

        // null input should also yield -1
        assertEquals(-1, SyslogAppenderBase.facilityStringToint(null));
    }
}
