package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link SyslogAppenderBase#setSyslogHost(String)}.
 */
public class SyslogAppenderBase_setSyslogHost_6_SBDTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} that
     * exposes the protected {@code syslogHost} field via a public getter.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {
        @Override
        public void start() {
            // No‑op for testing
        }

        @Override
        public void stop() {
            // No‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        /** Exposes the protected {@code syslogHost} field for assertions. */
        public String getSyslogHost() {
            return this.syslogHost;
        }
    }

    @Test
    public void testSetSyslogHost() {
        TestAppender appender = new TestAppender();

        // Initially the syslogHost should be null
        assertNull("syslogHost should be null before it is set", appender.getSyslogHost());

        // Set a valid host name
        String host = "log.example.com";
        appender.setSyslogHost(host);

        // Verify that the field was updated correctly
        assertEquals("syslogHost should be updated to the value passed to setSyslogHost",
                     host, appender.getSyslogHost());

        // Setting a different host should overwrite the previous value
        String anotherHost = "10.0.0.5";
        appender.setSyslogHost(anotherHost);
        assertEquals("syslogHost should reflect the most recent value set",
                     anotherHost, appender.getSyslogHost());

        // Setting null should clear the field (the implementation simply assigns)
        appender.setSyslogHost(null);
        assertNull("syslogHost should become null after setting null", appender.getSyslogHost());
    }
}
