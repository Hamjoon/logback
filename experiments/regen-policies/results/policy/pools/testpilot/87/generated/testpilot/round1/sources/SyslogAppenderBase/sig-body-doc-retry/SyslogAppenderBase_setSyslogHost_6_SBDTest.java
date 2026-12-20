package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSyslogHost_6_SBDTest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and invoke the {@code setSyslogHost} method.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the host‑setting behaviour.
        }

        @Override
        public void start() {
            // No‑op – start logic is irrelevant for this test.
        }

        @Override
        public void stop() {
            // No‑op – stop logic is irrelevant for this test.
        }

        @Override
        protected Severity getSeverityForEvent(Object eventObject) {
            // Return a default severity; the actual value is irrelevant for this test.
            return Severity.INFO;
        }
    }

    @Test
    public void testSetSyslogHost() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // 1. Normal, non‑null host
        String host = "syslog.example.org";
        appender.setSyslogHost(host);
        assertEquals("The syslogHost should be set to the value passed to setSyslogHost",
                     host, appender.getSyslogHost());

        // 2. Setting the host to null should result in a null value being stored
        appender.setSyslogHost(null);
        assertNull("When setSyslogHost(null) is called, getSyslogHost() should return null",
                   appender.getSyslogHost());

        // 3. Empty string handling – the method stores the exact string given
        String empty = "";
        appender.setSyslogHost(empty);
        assertEquals("Empty string should be stored unchanged",
                     empty, appender.getSyslogHost());
    }
}
