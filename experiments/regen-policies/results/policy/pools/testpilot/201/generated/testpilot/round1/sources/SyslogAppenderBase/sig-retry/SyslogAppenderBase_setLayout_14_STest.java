package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setLayout_14_STest {

    @Test
    public void testSetLayout() {
        // Create a concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<String> appender = new SyslogAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }

            @Override
            public String getFacility() {
                return null;
            }

            @Override
            public void setFacility(String facility) {
                // No‑op for testing
            }

            @Override
            public String getSyslogHost() {
                return null;
            }

            @Override
            public void setSyslogHost(String syslogHost) {
                // No‑op for testing
            }

            @Override
            public int getPort() {
                return 0;
            }

            @Override
            public void setPort(int port) {
                // No‑op for testing
            }

            // The missing abstract method from SyslogAppenderBase
            @Override
            protected int getSeverityForEvent(String eventObject) {
                // Return a default severity (e.g., 0) for testing purposes
                return 0;
            }
        };

        // Initially the layout should be null
        assertNull("Layout should be null before setting", appender.getLayout());

        // Set a mock layout and verify it is stored correctly
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);
        assertSame("Layout should be the same instance that was set", mockLayout, appender.getLayout());

        // Setting a null layout should clear the stored layout
        appender.setLayout(null);
        assertNull("Layout should be null after setting null", appender.getLayout());
    }
}
