package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringListAppender_getLayout_4_STest {

    @Test
    public void testGetLayout() {
        // Create a fresh appender instance
        StringListAppender appender = new StringListAppender();

        // By default the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Create a mock Layout and assign it to the appender
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // The getter must return the exact same instance that was set
        assertSame("getLayout should return the layout that was set", mockLayout, appender.getLayout());
    }
}
