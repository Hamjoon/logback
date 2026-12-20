package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setSyslogHost(String)}.
 */
public class SyslogAppenderBase_setSyslogHost_6_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} required for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected int getSeverityForEvent(Object event) {
            // Return a dummy severity; the actual value is irrelevant for this test.
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing the append logic here.
        }
    }

    @Test
    public void testSetSyslogHost() throws Exception {
        // Create a concrete instance of the generic SyslogAppenderBase.
        SyslogAppenderBase<Object> appender = new TestSyslogAppender();

        // Access the private field that stores the host name.
        Field syslogHostField = SyslogAppenderBase.class.getDeclaredField("syslogHost");
        syslogHostField.setAccessible(true);

        // 1. Verify that a normal host string is stored correctly.
        String host = "example.loghost.com";
        appender.setSyslogHost(host);
        assertEquals(
                "The syslogHost field should contain the value set via setSyslogHost.",
                host,
                syslogHostField.get(appender));

        // 2. Verify that setting the host to null clears the field.
        appender.setSyslogHost(null);
        assertNull(
                "The syslogHost field should be null after setting a null value.",
                syslogHostField.get(appender));
    }
}
