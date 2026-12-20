package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_SDTest {

    @Test
    public void testSetMaxMessageSize() throws Exception {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected String getRemoteHost() {
                return "localhost";
            }

            @Override
            protected int getPort() {
                return 514;
            }
        };

        // Verify the default (optional, just for completeness)
        // The default is documented as 65400, but we focus on the setter behavior.

        int newSize = 12345;
        appender.setMaxMessageSize(newSize);

        // Use reflection to read the private field that stores the size.
        Field maxMessageSizeField = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        maxMessageSizeField.setAccessible(true);
        int actualSize = (int) maxMessageSizeField.get(appender);

        assertEquals("The maxMessageSize field should be updated by setMaxMessageSize()", newSize, actualSize);
    }
}
