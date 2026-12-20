package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setFacility(String)}.
 */
public class SyslogAppenderBase_setFacility_8_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} required for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // For the purpose of this test the severity is irrelevant.
            // Return a default value (e.g., INFO severity = 6) to satisfy the abstract contract.
            return 6;
        }
    }

    /**
     * Retrieves the protected {@code facility} field from a {@link SyslogAppenderBase}
     * instance via reflection.
     */
    private static int getFacility(SyslogAppenderBase<?> appender) {
        try {
            Field f = SyslogAppenderBase.class.getDeclaredField("facility");
            f.setAccessible(true);
            return f.getInt(appender);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access facility field", e);
        }
    }

    @Test
    public void testSetFacility() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // ----- valid facility string -----
        appender.setFacility("LOCAL0");
        int facility = getFacility(appender);
        // According to the syslog RFC, LOCAL0 corresponds to the integer value 16.
        assertEquals("Facility should be set to LOCAL0 (16)", 16, facility);

        // ----- invalid facility string -----
        try {
            appender.setFacility("NOT_A_FACILITY");
            fail("Expected IllegalArgumentException for an unknown facility string");
        } catch (IllegalArgumentException expected) {
            // expected path – the method should reject unknown facility names
            assertThat(expected.getMessage(),
                    org.hamcrest.Matchers.containsString("Invalid facility"));
        }
    }
}
