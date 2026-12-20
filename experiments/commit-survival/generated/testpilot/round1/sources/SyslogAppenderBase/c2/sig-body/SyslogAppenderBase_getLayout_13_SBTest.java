package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getLayout()}.
 */
public class SyslogAppenderBase_getLayout_13_SBTest {

    @Test
    public void testGetLayout() {
        // Create a mock Layout instance
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Create a mock of the abstract SyslogAppenderBase that calls real methods
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>)
                Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Initially the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Set the layout using the inherited setter
        appender.setLayout(mockLayout);

        // Verify that getLayout returns the same instance that was set
        assertSame("getLayout should return the layout that was set", mockLayout, appender.getLayout());
    }
}
