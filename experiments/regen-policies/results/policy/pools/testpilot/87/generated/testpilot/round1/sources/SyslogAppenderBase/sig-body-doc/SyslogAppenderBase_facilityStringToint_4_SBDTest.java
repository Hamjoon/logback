package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.HashMap;

public class SyslogAppenderBase_facilityStringToint_4_SBDTest {

    @Test
    public void testFacilityStringToint() {
        // Verify correct mapping (case‑insensitive)
        Map<String, Integer> expected = new HashMap<>();
        expected.put("KERN",     SyslogConstants.LOG_KERN);
        expected.put("USER",     SyslogConstants.LOG_USER);
        expected.put("MAIL",     SyslogConstants.LOG_MAIL);
        expected.put("DAEMON",   SyslogConstants.LOG_DAEMON);
        expected.put("AUTH",     SyslogConstants.LOG_AUTH);
        expected.put("SYSLOG",   SyslogConstants.LOG_SYSLOG);
        expected.put("LPR",      SyslogConstants.LOG_LPR);
        expected.put("NEWS",     SyslogConstants.LOG_NEWS);
        expected.put("UUCP",     SyslogConstants.LOG_UUCP);
        expected.put("CRON",     SyslogConstants.LOG_CRON);
        expected.put("AUTHPRIV", SyslogConstants.LOG_AUTHPRIV);
        expected.put("FTP",      SyslogConstants.LOG_FTP);
        expected.put("NTP",      SyslogConstants.LOG_NTP);
        expected.put("AUDIT",    SyslogConstants.LOG_AUDIT);
        expected.put("ALERT",    SyslogConstants.LOG_ALERT);
        expected.put("CLOCK",    SyslogConstants.LOG_CLOCK);
        expected.put("LOCAL0",   SyslogConstants.LOG_LOCAL0);
        expected.put("LOCAL1",   SyslogConstants.LOG_LOCAL1);
        expected.put("LOCAL2",   SyslogConstants.LOG_LOCAL2);
        expected.put("LOCAL3",   SyslogConstants.LOG_LOCAL3);
        expected.put("LOCAL4",   SyslogConstants.LOG_LOCAL4);
        expected.put("LOCAL5",   SyslogConstants.LOG_LOCAL5);
        expected.put("LOCAL6",   SyslogConstants.LOG_LOCAL6);
        expected.put("LOCAL7",   SyslogConstants.LOG_LOCAL7);

        // Test each entry with original case and lower case
        for (Map.Entry<String, Integer> e : expected.entrySet()) {
            String upper = e.getKey();
            String lower = upper.toLowerCase();
            int expectedVal = e.getValue();

            assertEquals("Upper case mapping failed for " + upper,
                    expectedVal,
                    SyslogAppenderBase.facilityStringToint(upper));

            assertEquals("Lower case mapping failed for " + lower,
                    expectedVal,
                    SyslogAppenderBase.facilityStringToint(lower));
        }

        // Verify that an unknown facility string throws IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
            fail("Expected IllegalArgumentException for unknown facility string");
        } catch (IllegalArgumentException ex) {
            assertThat(ex.getMessage(),
                    Matchers.containsString("UNKNOWN_FACILITY"));
        }
    }
}
