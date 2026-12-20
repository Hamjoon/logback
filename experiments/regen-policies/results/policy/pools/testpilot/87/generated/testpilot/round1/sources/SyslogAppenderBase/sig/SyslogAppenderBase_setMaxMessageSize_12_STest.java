package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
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
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        // The mock will execute concrete methods (like setMaxMessageSize) while
        // leaving abstract methods unimplemented (they are never called in this test).
        SyslogAppenderBase<?> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Define the size we want to set and invoke the method under test.
        int expectedSize = 2048;
        appender.setMaxMessageSize(expectedSize);

        // Use reflection to read the protected field 'maxMessageSize' that stores the value.
        Field maxMessageSizeField = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        maxMessageSizeField.setAccessible(true);
        int actualSize = (int) maxMessageSizeField.get(appender);

        // Verify that the setter correctly stored the value.
        assertEquals("maxMessageSize should be set to the value passed to setMaxMessageSize",
                expectedSize, actualSize);
    }
}
