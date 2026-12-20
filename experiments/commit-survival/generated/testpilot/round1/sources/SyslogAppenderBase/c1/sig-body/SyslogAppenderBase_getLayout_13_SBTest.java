package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getLayout_13_SBTest {

    @Test
    public void testGetLayout() {
        // Create a mock of the abstract SyslogAppenderBase that calls real methods.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>) Mockito.mock(
                SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Initially the layout should be null.
        assertNull("Layout must be null before it is set", appender.getLayout());

        // Create a mock Layout and assign it to the appender.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // After setting, getLayout should return the same instance.
        assertSame("getLayout should return the layout that was set", mockLayout, appender.getLayout());
    }
}
