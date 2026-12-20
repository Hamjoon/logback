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

        /**
         * {@link SyslogAppenderBase} requires subclasses to provide a severity for
         * each event. For the purpose of this test any valid severity is fine.
         */
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            return SyslogConstants.SEVERITY_INFO; // arbitrary valid severity
        }
    }

    @Test
    public void testSetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. Verify the default facility (Logback defaults to USER)
        int defaultFacility = appender.getFacility();
        // USER = 1 << 3 = 8
        assertEquals("Default facility should be USER", 1 << 3, defaultFacility);

        // 2. Set a valid facility using mixed case and verify conversion
        appender.setFacility("LoCaL3");
        // LOCAL3 = 19 << 3 = 152
        assertEquals("Facility should be set to LOCAL3", 19 << 3, appender.getFacility());

        // 3. Attempt to set an invalid facility – the value must remain unchanged
        int facilityBeforeInvalid = appender.getFacility();
        appender.setFacility("invalid-facility-name");
        assertEquals("Facility must stay unchanged after an invalid value",
                facilityBeforeInvalid, appender.getFacility());
    }
}
