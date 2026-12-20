package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getLayout_13_STest {

    @Test
    public void testGetLayout() {
        // Create a mock of the abstract SyslogAppenderBase that calls real methods
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Create a mock Layout instance
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Set the layout on the appender
        appender.setLayout(mockLayout);

        // getLayout() must now return the layout we just set
        assertSame("getLayout() should return the layout that was set", mockLayout, appender.getLayout());

        // Re‑calling getLayout() must consistently return the same instance
        assertSame("Subsequent calls to getLayout() must return the same instance",
                mockLayout, appender.getLayout());
    }
}
