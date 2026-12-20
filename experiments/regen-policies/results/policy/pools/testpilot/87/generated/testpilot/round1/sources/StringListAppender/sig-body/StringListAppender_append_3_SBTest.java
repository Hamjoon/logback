package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringListAppender_append_3_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create a mock Layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout("event")).thenReturn("formatted-event");

        // Create the appender and inject the mock layout
        StringListAppender<String> appender = new StringListAppender<>();

        // The layout field is protected; set it via reflection
        Field layoutField = StringListAppender.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        layoutField.set(appender, mockLayout);

        // Act: invoke the protected append method via reflection
        Method appendMethod = StringListAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        appendMethod.invoke(appender, "event");

        // Assert: the formatted string should be stored in the internal list
        // Try to obtain the list via a public getter if it exists, otherwise via reflection
        List<String> resultList;
        try {
            // If a public getter exists (e.g., getStrList()), use it
            Method getter = StringListAppender.class.getMethod("getStrList");
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) getter.invoke(appender);
            resultList = list;
        } catch (NoSuchMethodException e) {
            // Fallback: access the protected field directly
            Field listField = StringListAppender.class.getDeclaredField("strList");
            listField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) listField.get(appender);
            resultList = list;
        }

        assertThat("Appender should have recorded exactly one formatted event",
                resultList, contains("formatted-event"));
    }
}
