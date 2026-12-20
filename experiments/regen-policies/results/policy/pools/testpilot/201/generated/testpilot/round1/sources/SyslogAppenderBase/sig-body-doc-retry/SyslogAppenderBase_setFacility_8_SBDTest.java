package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_SBDTest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} that
     * exposes the protected {@code facilityStr} field for verification.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the base functionality for the test.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // The severity is irrelevant for this test; return a dummy value.
            return 0;
        }

        /** Expose the protected field for assertions. */
        String getFacilityStr() {
            return this.facilityStr;
        }
    }

    @Test
    public void testSetFacility() {
        TestAppender appender = new TestAppender();

        // 1. Null input should leave the internal string as null.
        appender.setFacility(null);
        assertNull("facilityStr should be null when setFacility(null) is called", appender.getFacilityStr());

        // 2. Input with surrounding whitespace should be trimmed.
        appender.setFacility("  USER  ");
        assertEquals("facilityStr should be trimmed", "USER", appender.getFacilityStr());

        // 3. Input with mixed case should retain its case (method does not alter case).
        appender.setFacility("dAeMoN");
        assertEquals("facilityStr should retain original case after trimming", "dAeMoN", appender.getFacilityStr());

        // 4. Empty string (after trimming) should be stored as an empty string, not null.
        appender.setFacility("   ");
        assertEquals("facilityStr should be empty string after trimming whitespace-only input", "", appender.getFacilityStr());
    }
}
