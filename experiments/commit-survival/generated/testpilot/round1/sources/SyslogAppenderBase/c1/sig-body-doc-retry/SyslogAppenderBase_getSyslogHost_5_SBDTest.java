package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getSyslogHost_5_SBDTest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the {@code getSyslogHost()} method.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually send anything.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // The actual severity is irrelevant for this test; return a dummy value.
            return 0;
        }
    }

    @Test
    public void testGetSyslogHost() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // By default the host should be {@code null}
        assertNull("Default syslogHost should be null", appender.getSyslogHost());

        // Set a specific host and verify the getter returns the same value
        String expectedHost = "my.syslog.server";
        appender.setSyslogHost(expectedHost);
        assertEquals("Getter should return the value set via setter", expectedHost, appender.getSyslogHost());
    }
}
