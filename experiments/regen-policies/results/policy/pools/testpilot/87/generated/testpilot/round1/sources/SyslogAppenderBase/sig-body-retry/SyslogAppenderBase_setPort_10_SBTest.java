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
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation – we only need the object to exist
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // Verify the default value (should be 0 as per the field's default initialization)
        assertEquals(0, getPortField(appender));

        // Set a new port and verify that the internal field reflects the change
        int expectedPort = 514;
        appender.setPort(expectedPort);
        assertEquals(expectedPort, getPortField(appender));
    }

    /**
     * Uses reflection to read the protected {@code port} field from a SyslogAppenderBase instance.
     *
     * @param appender the instance to inspect
     * @return the current value of the {@code port} field
     * @throws Exception if reflection fails
     */
    private static int getPortField(SyslogAppenderBase<?> appender) throws Exception {
        Field portField = SyslogAppenderBase.class.getDeclaredField("port");
        portField.setAccessible(true);
        return portField.getInt(appender);
    }
}
