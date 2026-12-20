package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringListAppender_getLayout_4_SBTest {

    @Test
    public void testGetLayout() {
        // Create a StringListAppender instance with a generic type (Object is sufficient for the test)
        StringListAppender<Object> appender = new StringListAppender<>();

        // Initially, no layout should be set
        assertNull("Layout should be null before being set", appender.getLayout());

        // Create a mock Layout
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);

        // Set the mock layout on the appender
        appender.setLayout(mockLayout);

        // Verify that getLayout returns the same instance that was set
        assertSame("getLayout should return the layout that was set", mockLayout, appender.getLayout());
    }
}
