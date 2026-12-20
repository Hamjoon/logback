package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_SBDTest {

    @Test
    public void testSetMaxMessageSize() throws Exception {
        // Create a mock of the abstract SyslogAppenderBase that calls real methods.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>) Mockito.mock(
                SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Choose a non‑default size to set.
        int expectedSize = 12345;
        appender.setMaxMessageSize(expectedSize);

        // Use reflection to read the private field that stores the size.
        Field maxMessageSizeField = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        maxMessageSizeField.setAccessible(true);
        int actualSize = (int) maxMessageSizeField.get(appender);

        // Verify that the setter correctly updated the field.
        assertEquals("maxMessageSize should be set to the value passed to setMaxMessageSize",
                expectedSize, actualSize);
    }
}
