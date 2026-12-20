package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class StringListAppender_setLayout_5_SBTest {

    @Test
    public void testSetLayout() {
        // Create a mock Layout that will be used by the appender.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.any())).thenReturn("formatted-event");

        // Instantiate the StringListAppender and inject the mock layout.
        StringListAppender<Object> appender = new StringListAppender<>();
        appender.setLayout(mockLayout);
        appender.start();               // AppenderBase requires start() before use.

        // Append a dummy event.
        Object event = new Object();
        appender.doAppend(event);

        // Verify that the layout was invoked exactly once with the supplied event.
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(event);

        // The appender should have stored the string returned by the layout.
        assertThat(appender.getStringList(), hasSize(1));
        assertThat(appender.getStringList().get(0), is("formatted-event"));
    }
}
