package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getLayout_13_SBTest {

    @Test
    public void testGetLayout() {
        // Create a concrete instance of the (abstract) SyslogAppenderBase
        SyslogAppenderBase<String> appender = new SyslogAppenderBase<String>() {
            // Minimal implementation of the abstract method required by SyslogAppenderBase
            @Override
            protected Severity getSeverityForEvent(String event) {
                // For the purpose of this test the actual severity is irrelevant
                return Severity.INFO;
            }
        };

        // 1. By default the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // 2. Install a mock Layout instance via reflection (SyslogAppenderBase does not expose a public setter)
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        try {
            java.lang.reflect.Field layoutField = SyslogAppenderBase.class.getDeclaredField("layout");
            layoutField.setAccessible(true);
            layoutField.set(appender, mockLayout);
        } catch (Exception e) {
            fail("Unable to inject mock Layout into SyslogAppenderBase: " + e);
        }

        // 3. Verify that getLayout returns the exact instance we injected
        Layout<String> retrievedLayout = appender.getLayout();
        assertSame("getLayout should return the Layout that was set", mockLayout, retrievedLayout);
    }
}
