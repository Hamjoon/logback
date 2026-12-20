package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringListAppender_setLayout_5_STest {

    @Test
    public void testSetLayout() {
        // Arrange: create the appender and a mock layout
        StringListAppender<Object> appender = new StringListAppender<>();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);

        Object event = new Object();
        Mockito.when(mockLayout.doLayout(event)).thenReturn("formatted-event");

        // Act: set the layout, start the appender and append an event
        appender.setLayout(mockLayout);
        appender.start();               // AppenderBase must be started before use
        appender.append(event);

        // Assert: the appender's internal list should contain the string produced by the layout
        // StringListAppender inherits the getList() method from ListAppender
        List<String> captured = appender.getList();
        assertThat("Exactly one formatted string should be recorded", captured, hasSize(1));
        assertThat("The recorded string must be the one returned by the layout",
                captured.get(0), is("formatted-event"));
    }
}
