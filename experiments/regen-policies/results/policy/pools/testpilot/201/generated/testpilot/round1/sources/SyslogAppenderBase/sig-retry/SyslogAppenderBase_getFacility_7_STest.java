package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code getFacility()}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the object to be non‑abstract for the test.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a dummy severity; the actual value is irrelevant for this test.
            return 6; // INFO severity (as defined by SyslogAppenderBase)
        }
    }

    @Test
    public void testGetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. Default facility should be "USER" as defined by Logback.
        assertEquals("Default facility should be USER", "USER", appender.getFacility());

        // 2. Setting a valid facility string should be reflected by getFacility().
        appender.setFacility("LOCAL0");
        assertEquals("Facility should be set to LOCAL0", "LOCAL0", appender.getFacility());

        // 3. The setter normalises the value to upper‑case.
        appender.setFacility("local1");
        assertEquals("Facility should be normalised to upper‑case", "LOCAL1", appender.getFacility());

        // 4. Supplying an unknown facility should result in an IllegalArgumentException.
        try {
            appender.setFacility("UNKNOWN_FACILITY");
            fail("Expected IllegalArgumentException for unknown facility");
        } catch (IllegalArgumentException e) {
            // expected – nothing to do
        }
    }
}
