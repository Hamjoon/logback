package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SyslogAppenderBase_facilityStringToint_4_SBTest {

    @Test
    public void testFacilityStringToint() {
        // valid facility strings (case‑insensitive)
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("user"));
        assertEquals(SyslogConstants.LOG_LOCAL5, SyslogAppenderBase.facilityStringToint("LoCaL5"));

        // invalid facility string should throw IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("FOO");
            fail("Expected IllegalArgumentException for invalid facility string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("FOO"));
        }
    }
}
