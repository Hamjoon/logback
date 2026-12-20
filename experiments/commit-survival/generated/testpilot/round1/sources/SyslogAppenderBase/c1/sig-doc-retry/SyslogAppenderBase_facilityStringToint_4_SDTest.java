package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_SDTest {

    @Test
    public void testFacilityStringToint() {
        // Known facilities – verify correct numeric mapping (facility value shifted left by 3 bits)
        assertEquals("USER should map to 8 (1 << 3)", 8, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals("LOCAL0 should map to 128 (16 << 3)", 128, SyslogAppenderBase.facilityStringToint("LOCAL0"));
        assertEquals("local0 should map to 128 (case‑insensitive,```java
package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_facilityStringToint_4_SDTest {

    @Test
    public void testFacilityStringToint() {
        // Known facilities – verify correct numeric mapping (facility value shifted left by 3 bits)
        assertEquals("USER should map to 8 (1 << 3)", 8, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals("LOCAL0 should map to 128 (16 << 3)", 128, SyslogAppenderBase.facilityStringToint("LOCAL0"));
        assertEquals("local0 should map to 128 (case‑insensitive, 16 << 3)", 128, SyslogAppenderBase.facilityStringToint("local0"));
        assertEquals("KERN should map to 0 (0 << 3)", 0, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals("LOCAL7 should map to 184 (23 << 3)", 184, SyslogAppenderBase.facilityStringToint("LOCAL7"));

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
