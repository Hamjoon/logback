package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.LoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_SBTest {

    @Test
    public void testSetFacility() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<LoggingEvent> appender = new SyslogAppenderBase<LoggingEvent>() {
            @Override
            protected void append(LoggingEvent eventObject) {
                // no‑op for testing
            }
        };

        // 1. Null input should leave facilityStr as null
        appender.setFacility(null);
        assertNull("facilityStr should be null when input is null", appender.facilityStr);

        // 2. Input with surrounding whitespace should be trimmed
        appender.setFacility("   local0   ");
        assertEquals("facilityStr should be trimmed", "local0", appender.facilityStr);

        // 3. Normal input without extra whitespace should be stored unchanged
        appender.setFacility("AUTH");
        assertEquals("facilityStr should match the supplied string", "AUTH", appender.facilityStr);
    }
}
