package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link StringListAppender}.
 */
public class StringListAppender_append_3_SBTest {

    @Test
    public void testAppend() {
        // Arrange: create a StringListAppender for String events
        StringListAppender<String> appender = new StringListAppender<>();

        // Mock a Layout that will be used by the appender
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout("event")).thenReturn("formatted-event");

        // Inject the mock layout into the appender (protected field, same package → direct access)
        appender.setLayout(mockLayout);

        // Act: invoke the protected append method (accessible because test class is in the same package)
        appender.append("event");

        // Assert: the formatted string should be stored in the internal list
        assertThat(appender.getStringList(), hasSize(1));
        assertThat(appender.getStringList().get(0), is("formatted-event"));

        // Verify that the layout's doLayout method was called exactly once with the given event
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout("event");
    }
}
