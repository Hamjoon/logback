package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringListAppender_getLayout_4_STest {

    @Test
    public void testGetLayout() {
        // Create a fresh appender – its layout should be null initially.
        StringListAppender<Object> appender = new StringListAppender<>();
        assertNull("Layout should be null before any assignment", appender.getLayout());

        // Mock a Layout and assign it to the appender.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);
        assertSame("getLayout() must return the layout that was set", mockLayout, appender.getLayout());

        // Reset the layout to null and verify again.
        appender.setLayout(null);
        assertNull("Layout should be null after being cleared", appender.getLayout());
    }
}
