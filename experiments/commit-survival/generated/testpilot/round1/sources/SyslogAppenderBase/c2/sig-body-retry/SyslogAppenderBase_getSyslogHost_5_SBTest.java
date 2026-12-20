package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#getSyslogHost()}.
 */
public class SyslogAppenderBase_getSyslogHost_5_SBTest {

    @Test
    public void testGetSyslogHost() throws Exception {
        // Create a concrete instance of the abstract SyslogAppenderBase using an anonymous subclass.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing.
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test.
                return 0;
            }
        };

        // 1. Verify the default value is null.
        assertNull("Default syslogHost should be null", appender.getSyslogHost());

        // 2. Set a custom host value via reflection (in case a public setter is not available).
        String expectedHost = "my.syslog.server";
        Field hostField = SyslogAppenderBase.class.getDeclaredField("syslogHost");
        hostField.setAccessible(true);
        hostField.set(appender, expectedHost);

        // 3. Verify that getSyslogHost() returns the value we just set.
        assertEquals("getSyslogHost should return the value set via reflection",
                     expectedHost, appender.getSyslogHost());
    }
}
