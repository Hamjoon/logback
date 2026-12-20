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
        // Create the appender under test
        StringListAppender<Object> appender = new StringListAppender<>();

        // By default the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Create a mock Layout and set it on the appender
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // getLayout should now return the same mock instance
        Layout<Object> retrievedLayout = appender.getLayout();
        assertNotNull("Layout should not be null after being set", retrievedLayout);
        assertSame("getLayout should return the exact Layout instance that was set", mockLayout, retrievedLayout);
    }
}
