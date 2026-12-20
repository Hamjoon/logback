package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link StringListAppender#setLayout(Layout)}.
 */
public class StringListAppender_setLayout_5_STest {

    @Test
    public void testSetLayout() throws Exception {
        // Arrange: create the appender and a mock layout
        StringListAppender<String> appender = new StringListAppender<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        String input = "raw-event";
        String formatted = "formatted-event";

        // Stub the layout to return a known string
        Mockito.when(mockLayout.doLayout(input)).thenReturn(formatted);

        // Act: set the layout, start the appender and append an event
        appender.setLayout(mockLayout);
        appender.start();               // required before doAppend
        appender.doAppend(input);       // append the raw event

        // Assert: the layout's doLayout method was invoked
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(input);

        // Retrieve the internal list via reflection (StringListAppender does not expose a public getter)
        Field listField = StringListAppender.class.getDeclaredField("stringList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> stringList = (List<String>) listField.get(appender);

        // Assert: the appender stored the formatted string
        assertThat(stringList, hasSize(1));
        assertThat(stringList.get(0), is(formatted));
    }
}
