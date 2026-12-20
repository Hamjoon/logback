package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSyslogHost_6_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} that
     * exposes the protected {@code syslogHost} field via a public getter.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete class to instantiate.
        }

        /** Required abstract method – we simply return INFO for any event. */
        @Override
        protected Severity getSeverityForEvent(Object eventObject) {
            return Severity.INFO;
        }

        /** Expose the protected field for verification. */
        public String getSyslogHost() {
            return this.syslogHost;
        }
    }

    @Test
    public void testSetSyslogHost() {
        TestSyslogAppender appender = new TestSyslogAppender();

        // Normal, non‑null host
        String host = "syslog.example.com";
        appender.setSyslogHost(host);
        assertEquals("The syslogHost should be set to the provided value", host, appender.getSyslogHost());

        // Null host – the setter should simply assign null
        appender.setSyslogHost(null);
        assertNull("The syslogHost should be null after setting null", appender.getSyslogHost());
    }
}
