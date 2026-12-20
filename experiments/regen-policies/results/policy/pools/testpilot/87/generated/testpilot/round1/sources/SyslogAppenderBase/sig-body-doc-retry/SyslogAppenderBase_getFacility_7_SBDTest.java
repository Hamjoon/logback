package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_SBDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise {@code getFacility()}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the facility handling.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a dummy severity; the actual value is irrelevant for this test.
            return 0;
        }
    }

    @Test
    public void testGetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. Verify the default facility string supplied by Logback.
        // According to Logback's implementation the default is "LOCAL0".
        assertEquals("LOCAL0", appender.getFacility());

        // 2. Change the facility using the public setter and verify the getter reflects it.
        appender.setFacility("USER");
        assertEquals("USER", appender.getFacility());

        // 3. Setting an invalid facility should leave the previous valid value unchanged.
        // SyslogAppenderBase validates the value and ignores illegal ones.
        appender.setFacility("INVALID_FACILITY");
        // The value should still be "USER".
        assertEquals("USER", appender.getFacility());
    }
}
