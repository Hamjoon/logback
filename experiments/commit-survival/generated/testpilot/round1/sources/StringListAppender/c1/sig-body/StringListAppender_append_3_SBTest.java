package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringListAppender_append_3_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create a mock Layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        when(mockLayout.doLayout("event")).thenReturn("formatted-event");

        // Create the appender instance
        StringListAppender<String> appender = new StringListAppender<>();

        // Inject the mock Layout via reflection
        Field layoutField = StringListAppender.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        layoutField.set(appender, mockLayout);

        // Ensure the internal list is initialised (in case the constructor didn't)
        Field listField = StringListAppender.class.getDeclaredField("strList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> internalList = (List<String>) listField.get(appender);
        if (internalList == null) {
            internalList = new ArrayList<>();
            listField.set(appender, internalList);
        }

        // Act: invoke the protected append method via reflection
        Method appendMethod = StringListAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        appendMethod.invoke(appender, "event");

        // Assert: the layout was called once with the event
        verify(mockLayout, times(1)).doLayout("event");

        // Assert: the formatted string was added to the internal list
        assertEquals(1, internalList.size());
        assertEquals("formatted-event", internalList.get(0));
    }
}
