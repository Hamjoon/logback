package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringListAppender_setLayout_5_SBTest {

    @Test
    public void testSetLayout() {
        // Arrange: create a mock Layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        when(mockLayout.doLayout(any())).thenReturn("formatted-event");

        // Create the appender and inject the mock layout
        StringListAppender<Object> appender = new StringListAppender<>();
        appender.setLayout(mockLayout);
        appender.start();

        // Act: append a dummy event
        Object dummyEvent = new Object();
        appender.doAppend(dummyEvent);

        // Assert: the layout was used and the formatted string was stored
        // StringListAppender exposes its internal list via getStringList()
        List<String> output = appender.getStringList();
        assertEquals("Exactly one formatted entry should be stored", 1, output.size());
        assertEquals("The stored entry should be the layout's output", "formatted-event", output.get(0));

        // Verify that the layout's doLayout method was invoked with the same event
        verify(mockLayout, times(1)).doLayout(dummyEvent);
    }
}
