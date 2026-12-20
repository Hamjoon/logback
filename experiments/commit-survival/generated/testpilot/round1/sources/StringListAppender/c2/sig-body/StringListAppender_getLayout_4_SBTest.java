package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link StringListAppender#getLayout()}.
 */
public class StringListAppender_getLayout_4_SBTest {

    @Test
    public void testGetLayout() throws Exception {
        // Create a fresh appender instance
        StringListAppender<Object> appender = new StringListAppender<>();

        // By default the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Create a mock Layout instance
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Use reflection to inject the mock layout into the private field
        Field layoutField = StringListAppender.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        layoutField.set(appender, mockLayout);

        // Verify that getLayout returns the layout we injected
        assertSame("getLayout should return the layout that was set", mockLayout, appender.getLayout());
    }
}
