package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class StringListAppender_append_3_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: mock a Layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        String event = "test-event";
        String formatted = "formatted-event";
        Mockito.when(mockLayout.doLayout(event)).thenReturn(formatted);

        // Create the appender and inject the mock layout
        StringListAppender<String> appender = new StringListAppender<>();
        appender.setLayout(mockLayout);

        // Act: invoke the protected append(E) method via reflection
        Method appendMethod = StringListAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        appendMethod.invoke(appender, event);

        // Assert: the formatted string should be stored in the internal list
        List<String> captured = appender.getList();   // corrected method name
        assertEquals(1, captured.size());
        assertThat(captured, contains(formatted));

        // Verify that the layout was used exactly once
        verify(mockLayout, times(1)).doLayout(event);
    }
}
