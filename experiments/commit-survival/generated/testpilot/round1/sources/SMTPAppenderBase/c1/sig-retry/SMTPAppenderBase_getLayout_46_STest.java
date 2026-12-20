package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getLayout()}.
 */
public class SMTPAppenderBase_getLayout_46_STest {

    @Test
    public void testGetLayout() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation for testing.
            }

            @Override
            public String getSubjectStr(Object eventObject) {
                return "test-subject";
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test; return null.
                return null;
            }
        };

        // 1. By default the layout should be null.
        assertNull("Layout should be null before it is set", appender.getLayout());

        // 2. After setting a layout, getLayout() must return the same instance.
        Layout<Object> firstLayout = Mockito.mock(Layout.class);
        appender.setLayout(firstLayout);
        assertSame("getLayout() should return the layout that was set", firstLayout, appender.getLayout());

        // 3. Changing the layout should be reflected by the getter.
        Layout<Object> secondLayout = Mockito.mock(Layout.class);
        appender.setLayout(secondLayout);
        assertSame("getLayout() should reflect the most recently set layout", secondLayout, appender.getLayout());
    }
}
