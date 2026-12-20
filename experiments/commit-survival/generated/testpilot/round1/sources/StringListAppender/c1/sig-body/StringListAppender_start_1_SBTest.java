package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the {@code start()} method of {@link StringListAppender}.
 */
public class StringListAppender_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // 1) layout == null  -> start() should NOT start the appender,
        //    but it must still clear the internal list.
        // --------------------------------------------------------------------
        StringListAppender<Object> appender1 = new StringListAppender<>();
        Field listField = StringListAppender.class.getDeclaredField("strList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> list1 = (List<String>) listField.get(appender1);
        list1.add("pre‑start‑value");
        appender1.start();

        assertFalse("Appender must not be started when layout is null", appender1.isStarted());
        assertTrue("Internal list must be cleared even when layout is null", list1.isEmpty());

        // --------------------------------------------------------------------
        // 2) layout != null && layout.isStarted() == false
        //    -> start() should NOT start the appender, but must clear the list.
        // --------------------------------------------------------------------
        StringListAppender<Object> appender2 = new StringListAppender<>();
        Layout<Object> layoutMockNotStarted = Mockito.mock(Layout.class);
        Mockito.when(layoutMockNotStarted.isStarted()).thenReturn(false);
        appender2.setLayout(layoutMockNotStarted);

        @SuppressWarnings("unchecked")
        List<String> list2 = (List<String>) listField.get(appender2);
        list2.add("another‑value");
        appender2.start();

        assertFalse("Appender must not be started when layout is not started", appender2.isStarted());
        assertTrue("Internal list must be cleared when layout is not started", list2.isEmpty());

        // --------------------------------------------------------------------
        // 3) layout != null && layout.isStarted() == true
        //    -> start() should start the appender and clear the list.
        // --------------------------------------------------------------------
        StringListAppender<Object> appender3 = new StringListAppender<>();
        Layout<Object> layoutMockStarted = Mockito.mock(Layout.class);
        Mockito.when(layoutMockStarted.isStarted()).thenReturn(true);
        appender3.setLayout(layoutMockStarted);

        @SuppressWarnings("unchecked")
        List<String> list3 = (List<String>) listField.get(appender3);
        list3.add("yet‑another‑value");
        appender3.start();

        assertTrue("Appender must be started when layout is started", appender3.isStarted());
        assertTrue("Internal list must be cleared when layout is started", list3.isEmpty());
    }
}
