package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_SBDTest {

    @Test
    public void testFacilityStringToint() {
        // Verify correct mapping (case‑insensitive)
        Object[][] mappings = {
                {"KERN",     SyslogConstants.LOG_KERN},
                {"user",     SyslogConstants.LOG_USER},
                {"MaIl",     SyslogConstants.LOG_MAIL},
                {"daemon",   SyslogConstants.LOG_DAEMON},
                {"AUTH",     SyslogConstants.LOG_AUTH},
                {"syslog",   SyslogConstants.LOG_SYSLOG},
                {"LPR",      SyslogConstants.LOG_LPR},
                {"news",     SyslogConstants.LOG_NEWS},
                {"UUCP",     SyslogConstants.LOG_UUCP},
                {"cron",     SyslogConstants.LOG_CRON},
                {"AUTHPRIV", SyslogConstants.LOG_AUTHPRIV},
                {"ftp",      SyslogConstants.LOG_FTP},
                {"NTP",      SyslogConstants.LOG_NTP},
                {"audit",    SyslogConstants.LOG_AUDIT},
                {"ALERT",    SyslogConstants.LOG_ALERT},
                {"clock",    SyslogConstants.LOG_CLOCK},
                {"LOCAL0",   SyslogConstants.LOG_LOCAL0},
                {"local1",   SyslogConstants.LOG_LOCAL1},
                {"LOCAL2",   SyslogConstants.LOG_LOCAL2},
                {"local3",   SyslogConstants.LOG_LOCAL3},
                {"LOCAL4",   SyslogConstants.LOG_LOCAL4},
                {"local5",   SyslogConstants.LOG_LOCAL5},
                {"LOCAL6",   SyslogConstants.LOG_LOCAL6},
                {"local7",   SyslogConstants.LOG_LOCAL7}
        };

        for (Object[] pair : mappings) {
            String facilityStr = (String) pair[0];
            int expected = (int) pair[1];
            int actual = SyslogAppenderBase.facilityStringToint(facilityStr);
            assertEquals("Mapping for facility '" + facilityStr + "' is incorrect", expected, actual);
        }

        // Verify that an unknown facility throws IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
            fail("Expected IllegalArgumentException for unknown facility string");
        } catch (IllegalArgumentException e) {
            // expected exception – optionally verify message content
            assertTrue(e.getMessage().contains("UNKNOWN_FACILITY"));
        }
    }
}
