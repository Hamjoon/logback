package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_STest {

    @Test
    public void testSetMaxMessageSize() throws Exception {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a default severity (e.g., INFO = 0) for the test
                return 0;
            }
        };

        // Verify the default value (should be 0 according to Logback source)
        Field field = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        field.setAccessible(true);
        assertEquals(0, field.getInt(appender));

        // Set a new max message size and verify the internal field is updated
        int newSize = 1024;
        appender.setMaxMessageSize(newSize);
        assertEquals(newSize, field.getInt(appender));
    }
}
