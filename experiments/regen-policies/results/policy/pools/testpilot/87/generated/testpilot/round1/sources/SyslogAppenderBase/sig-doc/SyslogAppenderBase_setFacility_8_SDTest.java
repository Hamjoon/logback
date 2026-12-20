package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.SyslogAppenderBase;
import ch.qos.logback.core.net.SyslogConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * invoke the protected {@code setFacility(String)} method and inspect the
     * resulting {@code facility} field.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        public void start() {
            // no‑op for testing
        }

        /** Expose the protected {@code facility} field for assertions. */
        int getFacility() {
            return this.facility;
        }
    }

    @Test
    public void testSetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. Verify the default facility (Logback defaults to USER)
        int defaultFacility = appender.getFacility();
        assertEquals("Default facility should be USER",
                SyslogConstants.FACILITY_USER, defaultFacility);

        // 2. Set a valid facility using mixed case and verify conversion
        appender.setFacility("LoCaL3");
        assertEquals("Facility should be set to LOCAL3",
                SyslogConstants.FACILITY_LOCAL3, appender.getFacility());

        // 3. Attempt to set an invalid facility – the value must remain unchanged
        int facilityBeforeInvalid = appender.getFacility();
        appender.setFacility("invalid-facility-name");
        assertEquals("Facility must stay unchanged after an invalid value",
                facilityBeforeInvalid, appender.getFacility());
    }
}
