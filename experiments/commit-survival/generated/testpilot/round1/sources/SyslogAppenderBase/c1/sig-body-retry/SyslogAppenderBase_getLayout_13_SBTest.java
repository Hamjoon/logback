package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getLayout_13_SBTest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} that
     * provides the abstract methods with dummy values. This allows us to
     * test the {@code getLayout}/{@code setLayout} behaviour without having
     * to mock the abstract class (which interferes with field initialisation).
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        protected String getSyslogHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 514;
        }

        @Override
        protected String getFacility() {
            return "LOCAL0";
        }

        @Override
        protected String getSuffixPattern() {
            return "";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in layout handling.
        }
    }

    @Test
    public void testGetLayout() {
        // Use a real instance of the concrete subclass.
        TestSyslogAppender appender = new TestSyslogAppender();

        // Initially the layout should be null.
        assertNull("Layout must be null before it is set", appender.getLayout());

        // Create a mock Layout and assign it to the appender.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // After setting, getLayout should return the same instance.
        assertSame("getLayout should return the layout that was set",
                mockLayout, appender.getLayout());
    }
}
