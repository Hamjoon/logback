package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_SBDTest {

    /**
     * Concrete subclass of {@link SyslogAppenderBase} used only for testing the
     * {@code getSyslogHost()} method. The generic type parameter is {@code Object}
     * because the actual event type is irrelevant for this test.
     *
     * <p>The only abstract method that must be implemented is
     * {@code getSeverityForEvent(Object)}; for the purpose of this test we can
     * return a constant value (e.g., {@code 0}) because the severity is never
     * used.</p>
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we never actually append anything in this test.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // The severity is irrelevant for the getSyslogHost tests.
            return 0;
        }
    }

    @Test
    public void testGetSyslogHost() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // By default the syslogHost field should be null.
        assertNull("Default syslogHost should be null", appender.getSyslogHost());

        // Set a normal host name and verify the getter returns it.
        String host = "my.syslog.server";
        appender.setSyslogHost(host);
        assertEquals("Getter should return the host set via setter", host, appender.getSyslogHost());

        // Setting an empty string should be reflected by the getter as well.
        appender.setSyslogHost("");
        assertEquals("Getter should return empty string when set to empty", "", appender.getSyslogHost());

        // Setting null explicitly should also be reflected.
        appender.setSyslogHost(null);
        assertNull("Getter should return null when syslogHost is set to null", appender.getSyslogHost());
    }
}
