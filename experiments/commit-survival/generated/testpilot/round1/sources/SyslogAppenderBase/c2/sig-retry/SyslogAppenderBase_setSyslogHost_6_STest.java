package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSyslogHost_6_STest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and invoke {@code setSyslogHost}. The {@code append} method is
     * a no‑op because the test does not need any real logging behaviour.
     * The abstract {@code getSeverityForEvent} method is also implemented with a
     * dummy return value.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (e.g., INFO = 6) – the actual value is irrelevant for this test.
            return 6;
        }
    }

    @Test
    public void testSetSyslogHost() throws Exception {
        TestSyslogAppender appender = new TestSyslogAppender();

        // --------------------------------------------------------------------
        // 1. Verify that a non‑null host string is stored correctly.
        // --------------------------------------------------------------------
        String host = "127.0.0.1";
        appender.setSyslogHost(host);

        Field syslogHostField = SyslogAppenderBase.class.getDeclaredField("syslogHost");
        syslogHostField.setAccessible(true);
        assertEquals("The syslogHost field should contain the value passed to setSyslogHost",
                     host, syslogHostField.get(appender));

        // --------------------------------------------------------------------
        // 2. Verify that passing null clears the stored host.
        // --------------------------------------------------------------------
        appender.setSyslogHost(null);
        assertNull("The syslogHost field should be null after setting a null host",
                   syslogHostField.get(appender));
    }
}
