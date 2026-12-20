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
        // This gives us an instance with the actual implementation of
        // getMaxMessageSize() (and the corresponding setter) while
        // avoiding the need to implement any abstract methods.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Verify the default value matches the constant defined in CoreConstants.
        int defaultSize = appender.getMaxMessageSize();
        assertEquals("Default maxMessageSize should be CoreConstants.DEFAULT_MAX_MESSAGE_SIZE",
                CoreConstants.DEFAULT_MAX_MESSAGE_SIZE, defaultSize);

        // 2. Change the size via the public setter and verify the getter reflects the change.
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);
        assertEquals("After setting, getMaxMessageSize should return the new value", newSize, appender.getMaxMessageSize());
    }
}
