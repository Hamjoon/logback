package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class StringListAppender_append_3_STest {

    /**
     * A thin wrapper that makes the protected {@code append(E)} method visible for testing.
     */
    private static class TestableStringListAppender<E> extends StringListAppender<E> {
        void exposeAppend(E event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() throws Exception {
        // ---------- scenario 1 : layout is present ----------
        // create a mock layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout("event1")).thenReturn("formatted-event1");

        // instantiate the testable appender and inject the mock layout
        TestableStringListAppender<String> appenderWithLayout = new TestableStringListAppender<>();
        appenderWithLayout.setLayout(mockLayout);

        // invoke the protected method via the wrapper
        appenderWithLayout.exposeAppend("event1");

        // retrieve the internal list via reflection
        Field listField = StringListAppender.class.getDeclaredField("stringList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> capturedList1 = (List<String>) listField.get(appenderWithLayout);

        // verify that the layout was used and the formatted string was stored
        assertEquals(1, capturedList1.size());
        assertEquals("formatted-event1", capturedList1.get(0));

        // ---------- scenario 2 : no layout (fallback to toString) ----------
        TestableStringListAppender<Object> appenderNoLayout = new TestableStringListAppender<>();

        // ensure layout is null (default) – no need to set anything
        appenderNoLayout.exposeAppend(12345); // an Integer, toString() will be used

        // retrieve the internal list for the second appender
        Field listField2 = StringListAppender.class.getDeclaredField("stringList");
        listField2.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> capturedList2 = (List<String>) listField2.get(appenderNoLayout);

        // verify that the raw object's toString() result was stored
        assertEquals(1, capturedList2.size());
        assertEquals("12345", capturedList2.get(0));
    }
}
