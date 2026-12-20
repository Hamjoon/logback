package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_SBDTest {

    /**
     * Concrete subclass exposing the protected {@code facilityStr} field for verification.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the base class behaviour for the test.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Dummy severity – the actual value is irrelevant for this test.
            return 0;
        }

        String getFacilityStr() {
            return this.facilityStr;
        }
    }

    @Test
    public void testSetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. Null input should result in a null stored value.
        appender.setFacility(null);
        assertNull("Facility should be null when setFacility(null) is called", appender.getFacilityStr());

        // 2. Leading/trailing whitespace must be trimmed.
        appender.setFacility("  USER  ");
        assertEquals("Facility string should be trimmed", "USER", appender.getFacilityStr());

        // 3. Mixed‑case strings are stored unchanged (case‑insensitivity is handled elsewhere).
        appender.setFacility("LoCaL5");
        assertEquals("Facility string should retain original case", "LoCaL5", appender.getFacilityStr());

        // 4. Internal whitespace is preserved (only outer whitespace is trimmed).
        appender.setFacility("  AUTH PRIV  ");
        assertEquals("Only outer whitespace should be trimmed", "AUTH PRIV", appender.getFacilityStr());
    }
}
