package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getLayout_13_STest {

    @Test
    public void testGetLayout() {
        // Create a concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<String> appender = new SyslogAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }

            @Override
            public SyslogAppenderBase.Facility getFacility() {
                // Return any facility – it is not relevant for this test
                return SyslogAppenderBase.Facility.LOCAL0;
            }

            @Override
            protected int getSeverityForEvent(String eventObject) {
                // Return a dummy severity value; the actual value is irrelevant for this test
                return 0;
            }
        };

        // By default the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Create a mock Layout and assign it to the appender
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // Verify that getLayout returns the same instance that was set
        assertSame("getLayout should return the layout that was set", mockLayout, appender.getLayout());
    }
}
