package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the {@code getFacility()} method.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        // AppenderBase requires an implementation of {@code append}.
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing.
        }

        // SyslogAppenderBase declares an abstract method that must be supplied.
        // For the purpose of this test we can return any valid severity value.
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return INFO severity (6) – the actual value is irrelevant for the test.
            return 6;
        }
    }

    @Test
    public void testGetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // By default Logback uses the "USER" facility if none is set.
        // Verify that the default is indeed returned.
        assertEquals("USER", appender.getFacility());

        // Change the facility to a known valid value and verify the getter reflects it.
        appender.setFacility("LOCAL0");
        assertEquals("LOCAL0", appender.getFacility());

        // Setting the facility to another valid value should also be reflected.
        appender.setFacility("DAEMON");
        assertEquals("DAEMON", appender.getFacility());
    }
}
