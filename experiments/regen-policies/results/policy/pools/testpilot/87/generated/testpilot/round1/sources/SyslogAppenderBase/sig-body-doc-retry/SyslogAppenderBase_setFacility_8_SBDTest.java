package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_SBDTest {

    /**
     * A minimal concrete subclass of {@link SyslogAppenderBase} that exposes the
     * {@code facilityStr} field for verification and provides a stub implementation
     * of the abstract {@code getSeverityForEvent} method.
     */
    private static class TestableSyslogAppender extends SyslogAppenderBase<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        protected void append(Object eventObject) {
            // No‑op: we never actually log anything in this test.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity; the actual value is irrelevant for this test.
            return 0;
        }

        /** Expose the protected {@code facilityStr} field for assertions. */
        String getFacilityStr() {
            return this.facilityStr;
        }
    }

    @Test
    public void testSetFacility() {
        TestableSyslogAppender appender = new TestableSyslogAppender();

        // 1. Null input should result in a null facilityStr.
        appender.setFacility(null);
        assertNull("facilityStr should be null when setFacility(null) is called", appender.getFacilityStr());

        // 2. Input with surrounding whitespace should be trimmed.
        appender.setFacility("  USER  ");
        assertEquals("facilityStr should be trimmed of leading/trailing whitespace", "USER", appender.getFacilityStr());

        // 3. Input with mixed case should retain its case (setFacility does not alter case).
        appender.setFacility("kErN");
        assertEquals("facilityStr should retain the original case", "kErN", appender.getFacilityStr());

        // 4. Empty string (after trimming) should become an empty string, not null.
        appender.setFacility("   ");
        assertEquals("facilityStr should be an empty string after trimming whitespace-only input", "", appender.getFacilityStr());
    }
}
