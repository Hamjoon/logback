package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link StringListAppender#setLayout(Layout)}.
 */
public class StringListAppender_setLayout_5_STest {

    @Test
    public void testSetLayout() {
        // Arrange: create a mock Layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        Object event = new Object();
        String expectedFormatted = "formatted-event";
        Mockito.when(mockLayout.doLayout(event)).thenReturn(expectedFormatted);

        // Create the appender and inject the mock layout
        StringListAppender<Object> appender = new StringListAppender<>();
        appender.setLayout(mockLayout);
        appender.start(); // AppenderBase must be started before use

        // Act: append an event
        appender.doAppend(event);

        // Assert: layout was invoked and the formatted string was stored
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(event);
        // StringListAppender exposes its internal list via getList()
        List<String> captured = appender.getList();
        assertThat("String list should contain exactly one entry", captured, hasSize(1));
        assertThat("The stored string should be the one returned by the layout",
                captured.get(0), is(expectedFormatted));
    }
}
