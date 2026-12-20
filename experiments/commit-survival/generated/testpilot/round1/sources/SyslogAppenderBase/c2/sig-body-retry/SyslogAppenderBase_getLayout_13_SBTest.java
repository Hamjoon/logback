package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getLayout()}.
 */
public class SyslogAppenderBase_getLayout_13_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link SyslogAppenderBase}
     * so that we can instantiate it in the test.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need a concrete class for the layout tests.
        }
    }

    @Test
    public void testGetLayout() {
        // Create a mock Layout instance
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Use a real instance of the concrete subclass
        SyslogAppenderBase<Object> appender = new TestSyslogAppender();

        // Initially the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Set the layout using the inherited setter
        appender.setLayout(mockLayout);

        // Verify that getLayout returns the same instance that was set
        assertSame("getLayout should return the layout that was set", mockLayout, appender.getLayout());
    }
}
