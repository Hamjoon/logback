package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getLayout_13_STest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} that
     * allows us to test the {@code getLayout()} / {@code setLayout()} logic
     * without dealing with the complexities of the real abstract class.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need a concrete class for the test.
        }
    }

    @Test
    public void testGetLayout() {
        // Use a real instance of the concrete subclass instead of a mock.
        TestSyslogAppender appender = new TestSyslogAppender();

        // By default the layout should be null.
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Create a mock Layout instance.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Set the layout on the appender.
        appender.setLayout(mockLayout);

        // getLayout() must now return the layout we just set.
        assertSame("getLayout() should return the layout that was set",
                mockLayout, appender.getLayout());

        // Re‑calling getLayout() must consistently return the same instance.
        assertSame("Subsequent calls to getLayout() must return the same instance",
                mockLayout, appender.getLayout());
    }
}
