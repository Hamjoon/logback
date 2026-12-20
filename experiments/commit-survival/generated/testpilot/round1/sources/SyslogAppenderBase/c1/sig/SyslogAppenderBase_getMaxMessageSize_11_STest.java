package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getMaxMessageSize()}.
 */
public class SyslogAppenderBase_getMaxMessageSize_11_STest {

    @Test
    public void testGetMaxMessageSize() {
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default value matches the constant defined in CoreConstants.
        assertEquals("Default maxMessageSize should be CoreConstants.DEFAULT_MAX_MESSAGE_SIZE",
                CoreConstants.DEFAULT_MAX_MESSAGE_SIZE, appender.getMaxMessageSize());

        // Change the maxMessageSize and verify the getter reflects the new value.
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);
        assertEquals("After setting, maxMessageSize should return the new value",
                newSize, appender.getMaxMessageSize());
    }
}
