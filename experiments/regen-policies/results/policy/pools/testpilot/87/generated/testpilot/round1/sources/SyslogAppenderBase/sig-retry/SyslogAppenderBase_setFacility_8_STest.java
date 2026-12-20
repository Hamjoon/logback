package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code setFacility(String)}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        // --------------------------------------------------------------------
        // Required abstract methods – they are not used in this test.
        // --------------------------------------------------------------------
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // No‑op implementation – severity is irrelevant for this test.
            return 0;
        }

        // --------------------------------------------------------------------
        // Helper to expose the protected {@code facility} field (the integer value).
        // --------------------------------------------------------------------
        public int getFacilityInt() {
            return this.facility;
        }
    }

    @Test
    public void testSetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // --------------------------------------------------------------------
        // 1. Valid facility string – the internal integer should be updated.
        // --------------------------------------------------------------------
        appender.setFacility("LOCAL0");               // known valid name
        // According to RFC 3164, LOCAL0 maps to 16.
        assertEquals("Facility should be set to LOCAL0 (16)",
                16, appender.getFacilityInt());

        // --------------------------------------------------------------------
        // 2. Invalid facility string – the facility must stay unchanged and an
        //    error status should be recorded.
        // --------------------------------------------------------------------
        int facilityBefore = appender.getFacilityInt();
        appender.setFacility("THIS_IS_NOT_A_FACILITY");

        // The facility value must not have changed.
        assertEquals("Facility must remain unchanged after an invalid value",
                facilityBefore, appender.getFacilityInt());

        // Verify that an error status containing the expected message was added.
        StatusManager sm = appender.getStatusManager();
        boolean errorFound = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR &&
                               s.getMessage().contains("Invalid facility"));
        assertTrue("An error status should be recorded for an invalid facility string", errorFound);
    }
}
