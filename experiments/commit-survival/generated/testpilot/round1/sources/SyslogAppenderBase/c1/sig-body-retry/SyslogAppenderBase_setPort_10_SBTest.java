package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setPort(int)}.
 */
public class SyslogAppenderBase_setPort_10_SBTest {

    @Test
    public void testSetPort() throws Exception {
        // Create a minimal concrete subclass of SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            public void start() {
                // no‑op
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            // SyslogAppenderBase has an abstract method that must be implemented.
            // For the purpose of this test we can return any valid severity value.
            @Override
            protected int getSeverityForEvent(Object eventObject) {
                return 0; // dummy severity
            }
        };

        // Set a specific port value
        int expectedPort = 51423;
        appender.setPort(expectedPort);

        // Use reflection to read the protected 'port' field
        Field portField = SyslogAppenderBase.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        // Verify that the field was updated correctly
        assertEquals("The port field should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
