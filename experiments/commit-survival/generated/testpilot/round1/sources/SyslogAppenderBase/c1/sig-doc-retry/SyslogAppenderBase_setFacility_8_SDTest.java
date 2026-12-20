package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_SDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} that
     * provides the required abstract methods and exposes the protected
     * {@code facility} field via a public getter.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // dummy implementation – severity is irrelevant for this test
            return 0;
        }

        /** Expose the protected {@code facility} field for assertions. */
        public int getFacilityValue() {
            return this.facility;
        }
    }

    @Test
    public void testSetFacility() {
        TestAppender appender = new TestAppender();

        // 1. Verify that a valid facility string (case‑insensitive) is accepted
        appender.setFacility("local3");
        assertEquals(
                "Facility should be set to LOCAL3 (case‑insensitive)",
                expectedFacility("LOCAL3"),
                appender.getFacilityValue()
        );

        // 2. Verify another valid facility, using upper‑case input
        appender.setFacility("KERN");
        assertEquals(
                "Facility should be set to KERN",
                expectedFacility("KERN"),
                appender.getFacilityValue()
        );

        // 3. Verify that an unknown facility string results in IllegalArgumentException
        try {
            appender.setFacility("unknown-facility");
            fail("Expected IllegalArgumentException for an invalid facility string");
        } catch (IllegalArgumentException e) {
            // expected – optionally verify the message contains the offending value
            assertTrue(e.getMessage().contains("unknown-facility"));
        }
    }

    /**
     * Returns the integer value that {@link SyslogAppenderBase#setFacility(String)}
     * should store for the given facility name. The values are taken from the
     * standard syslog facility numbers (the same values used inside Logback's
     * {@code SyslogConstants}).
     *
     * @param name facility name in upper‑case (e.g. "KERN", "LOCAL3")
     * @return the corresponding facility integer
     */
    private static int expectedFacility(String name) {
        switch (name) {
            case "KERN":   return 0;   // SyslogConstants.FACILITY_KERN
            case "LOCAL3": return 19;  // SyslogConstants.FACILITY_LOCAL3
            default:
                throw new IllegalArgumentException("Unsupported facility for test: " + name);
        }
    }
}
