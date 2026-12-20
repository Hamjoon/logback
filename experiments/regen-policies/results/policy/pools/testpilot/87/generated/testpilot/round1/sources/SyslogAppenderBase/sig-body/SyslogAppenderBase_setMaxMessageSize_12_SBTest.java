package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_SBTest {

    @Test
    public void testSetMaxMessageSize() throws Exception {
        // Create a spy of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Define a test size and invoke the method under test.
        int expectedSize = 2048;
        appender.setMaxMessageSize(expectedSize);

        // Use reflection to read the private field that stores the size.
        Field maxMessageSizeField = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        maxMessageSizeField.setAccessible(true);
        int actualSize = (int) maxMessageSizeField.get(appender);

        // Verify that the field was updated correctly.
        assertEquals("maxMessageSize should be set to the value passed to setMaxMessageSize",
                     expectedSize, actualSize);
    }
}
