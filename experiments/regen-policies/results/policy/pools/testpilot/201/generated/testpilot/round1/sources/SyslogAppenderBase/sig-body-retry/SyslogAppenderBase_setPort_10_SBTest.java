package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class SyslogAppenderBase_setPort_10_SBTest {

    @Test
    public void testSetPort() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return a dummy severity – any value is acceptable for this test
                return Severity.INFO;
            }
        };

        int expectedPort = 12345;
        appender.setPort(expectedPort);

        try {
            Field portField = SyslogAppenderBase.class.getDeclaredField("port");
            portField.setAccessible(true);
            int actualPort = (int) portField.get(appender);
            assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access 'port' field via reflection: " + e);
        }
    }
}
