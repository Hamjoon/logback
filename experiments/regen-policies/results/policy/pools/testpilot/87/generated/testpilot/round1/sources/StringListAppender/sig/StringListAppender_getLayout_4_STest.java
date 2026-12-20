package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringListAppender#getLayout()}.
 */
public class StringListAppender_getLayout_4_STest {

    @Test
    public void testGetLayout() {
        // Create a StringListAppender instance (type parameter can be any Object, use String for simplicity)
        StringListAppender<String> appender = new StringListAppender<>();

        // By default the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Create a mock Layout and assign it to the appender
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // After setting, getLayout should return the same instance
        assertSame("getLayout should return the layout that was set", mockLayout, appender.getLayout());
    }
}
