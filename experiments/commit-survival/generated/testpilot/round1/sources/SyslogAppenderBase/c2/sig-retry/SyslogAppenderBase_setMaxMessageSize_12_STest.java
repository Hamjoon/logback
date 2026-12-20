package ch.qos.logback.core.net;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_STest {

    @Test
    public void testSetMaxMessageSize() throws Exception {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>) Mockito.mock(
                SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default value (as defined in SyslogAppenderBase) before any change.
        Field field = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        field.setAccessible(true);
        int defaultSize = (int) field.get(appender);
        assertEquals(SyslogAppenderBase.DEFAULT_MAX_MESSAGE_SIZE, defaultSize);

        // Set a new max message size.
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);

        // Verify that the internal field has been updated.
        int updatedSize = (int) field.get(appender);
        assertEquals(newSize, updatedSize);
    }
}
