package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the {@code getFacility()} method.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete class for testing getters/setters.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., INFO = 6) – the actual value is irrelevant for this test.
            return 6;
        }
    }

    @Test
    public void testGetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // By default the facility string should be {@code null}
        assertNull("Facility should be null before it is set", appender.getFacility());

        // Set a known facility and verify that the getter returns the same value
        String expectedFacility = "LOCAL0";
        appender.setFacility(expectedFacility);
        assertEquals("Getter should return the facility that was set",
                     expectedFacility, appender.getFacility());
    }
}
