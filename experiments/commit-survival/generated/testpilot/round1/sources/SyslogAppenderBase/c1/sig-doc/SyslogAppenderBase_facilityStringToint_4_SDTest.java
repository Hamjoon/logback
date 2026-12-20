package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SyslogAppenderBase_facilityStringToint_4_SDTest {

    @Test
    public void testFacilityStringToint() {
        // Known facilities – verify correct numeric mapping
        assertEquals("USER should map to 1", 1, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals("LOCAL0 should map to 16 (case‑insensitive)", 16, SyslogAppenderBase.facilityStringToint("LOCAL0"));
        assertEquals("local0 should map to 16 (case‑insensitive)", 16, SyslogAppenderBase.facilityStringToint("local0"));
        assertEquals("KERN should map to 0", 0, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals("LOCAL7 should map to 23", 23, SyslogAppenderBase.facilityStringToint("LOCAL7"));

        // Unknown facility – should throw IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY");
            fail("Expected IllegalArgumentException for unknown facility string");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Null input – should also throw IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint(null);
            fail("Expected IllegalArgumentException for null facility string");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Empty string – should throw IllegalArgumentException
        try {
            SyslogAppenderBase.facilityStringToint("");
            fail("Expected IllegalArgumentException for empty facility string");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
