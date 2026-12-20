package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link SyslogAppenderBase#setFacility(String)}.
 *
 * The original test used {@code ch.qos.logback.classic.spi.LoggingEvent},
 * which is not available on the class‑path of the kata.  To make the test
 * compile we introduce a minimal dummy event type and implement the
 * abstract {@code getSeverityForEvent} method required by
 * {@code SyslogAppenderBase}.
 */
public class SyslogAppenderBase_setFacility_8_SBTest {

    /** Simple placeholder event type – the appender does not need any
     *  real behaviour for this test. */
    private static class DummyEvent { }

    @Test
    public void testSetFacility() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<DummyEvent> appender = new SyslogAppenderBase<DummyEvent>() {
            @Override
            protected void append(DummyEvent eventObject) {
                // no‑op for testing
            }

            @Override
            protected int getSeverityForEvent(DummyEvent event) {
                // return a dummy severity – not used in this test
                return 0;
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
