package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getLayout()}.
 */
public class SyslogAppenderBase_getLayout_13_STest {

    @Test
    public void testGetLayout() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<String> appender = new SyslogAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }

            @Override
            protected int getSeverityForEvent(String eventObject) {
                // Return a dummy severity value; the actual value is irrelevant for this test
                return 0;
            }

            @Override
            public void start() {
                // No‑op for testing
            }

            @Override
            public void stop() {
                // No‑op for testing
            }
        };

        // 1. By default the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // 2. After setting a layout, getLayout() must return the same instance
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);
        assertSame("getLayout() should return the layout that was set", mockLayout, appender.getLayout());
    }
}
