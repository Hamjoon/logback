package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getMaxMessageSize()}.
 *
 * The original test referenced {@code CoreConstants.DEFAULT_MAX_MESSAGE_SIZE},
 * which does not exist in the version of Logback used for the kata.
 * Instead we verify the default value directly (it is defined in
 * {@link SyslogAppenderBase} as {@code 1024}) and then ensure the setter
 * correctly updates the value.
 */
public class SyslogAppenderBase_getMaxMessageSize_11_STest {

    @Test
    public void testGetMaxMessageSize() {
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        // This gives us an instance with the actual implementation of
        // getMaxMessageSize() (and the corresponding setter) while
        // avoiding the need to implement any abstract methods.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class,
                                                            Mockito.CALLS_REAL_METHODS);

        // 1. Verify the default value matches the value defined in SyslogAppenderBase.
        // In Logback the default is 1024 bytes.
        int defaultSize = appender.getMaxMessageSize();
        assertEquals("Default maxMessageSize should be 1024", 1024, defaultSize);

        // 2. Change the size via the public setter and verify the getter reflects the change.
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);
        assertEquals("After setting, getMaxMessageSize should return the new value",
                     newSize, appender.getMaxMessageSize());
    }
}
