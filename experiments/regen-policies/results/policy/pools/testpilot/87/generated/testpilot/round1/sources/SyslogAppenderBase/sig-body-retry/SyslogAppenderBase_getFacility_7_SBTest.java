package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_SBTest {

    // Minimal concrete subclass of the abstract SyslogAppenderBase
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (INFO = 6) – the actual value is irrelevant for this test
            return 6;
        }
    }

    @Test
    public void testGetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // 1. Verify the default facility string
        assertEquals("USER", appender.getFacility());

        // 2. Set a valid facility and verify the getter reflects the change
        appender.setFacility("LOCAL0");
        assertEquals("LOCAL0", appender.getFacility());

        // 3. Attempt to set an invalid facility – expect IllegalArgumentException
        try {
            appender.setFacility("INVALID_FACILITY");
            fail("Expected IllegalArgumentException when setting an unknown facility");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // 4. Ensure the facility value remains unchanged after the failed set attempt
        assertEquals("LOCAL0", appender.getFacility());
    }
}
