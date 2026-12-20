package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link StringListAppender#setLayout(Layout)}.
 */
public class StringListAppender_setLayout_5_SBTest {

    @Test
    public void testSetLayout() throws Exception {
        // Arrange: create a mock Layout and stub its doLayout method
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        Object event = new Object();
        String expectedFormatted = "formatted-event";
        Mockito.when(mockLayout.doLayout(event)).thenReturn(expectedFormatted);

        // Create the appender and inject the mock layout
        StringListAppender<Object> appender = new StringListAppender<>();
        appender.setLayout(mockLayout);
        appender.start(); // AppenderBase requires start before use

        // Act: append an event
        appender.doAppend(event);

        // Retrieve the internal list via reflection (the public getter is not available)
        @SuppressWarnings("unchecked")
        List<String> output = (List<String>) {
            Field f = appender.getClass().getDeclaredField("stringList");
            f.setAccessible(true);
            return f.get(appender);
        };

        // Assert: the layout was used and the formatted string was stored
        assertThat("Appender should have recorded exactly one entry", output, hasSize(1));
        assertThat("Recorded entry should be the value returned by the layout", output.get(0), is(expectedFormatted));

        // Verify interaction with the mock layout
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(event);
    }
}
