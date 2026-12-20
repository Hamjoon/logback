package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class StringListAppender_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1: layout is null -> start should NOT clear the list and
        // the appender must remain NOT started.
        // -----------------------------------------------------------------
        StringListAppender<String> appenderNullLayout = new StringListAppender<>();
        // access the private strList field
        Field listField = StringListAppender.class.getDeclaredField("strList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> list1 = (List<String>) listField.get(appenderNullLayout);
        list1.add("elem1");

        appenderNullLayout.start();

        assertFalse("Appender should not be started when layout is null", appenderNullLayout.isStarted());
        assertEquals("List must NOT be cleared when layout is null", 1, list1.size());

        // -----------------------------------------------------------------
        // Scenario 2: layout is present but NOT started -> start should NOT
        // clear the list and the appender must remain NOT started.
        // -----------------------------------------------------------------
        StringListAppender<String> appenderLayoutNotStarted = new StringListAppender<>();
        @SuppressWarnings("unchecked")
        List<String> list2 = (List<String>) listField.get(appenderLayoutNotStarted);
        Layout<String> layoutNotStarted = Mockito.mock(Layout.class);
        Mockito.when(layoutNotStarted.isStarted()).thenReturn(false);
        appenderLayoutNotStarted.setLayout(layoutNotStarted);
        list2.add("elem2");

        appenderLayoutNotStarted.start();

        assertFalse("Appender should not be started when layout is not started", appenderLayoutNotStarted.isStarted());
        assertEquals("List must NOT be cleared when layout is not started", 1, list2.size());

        // -----------------------------------------------------------------
        // Scenario 3: layout is present and started -> start should clear the
        // list and the appender must become started.
        // -----------------------------------------------------------------
        StringListAppender<String> appenderLayoutStarted = new StringListAppender<>();
        @SuppressWarnings("unchecked")
        List<String> list3 = (List<String>) listField.get(appenderLayoutStarted);
        Layout<String> layoutStarted = Mockito.mock(Layout.class);
        Mockito.when(layoutStarted.isStarted()).thenReturn(true);
        appenderLayoutStarted.setLayout(layoutStarted);
        list3.add("elem3");

        appenderLayoutStarted.start();

        assertTrue("Appender should be started when layout is started", appenderLayoutStarted.isStarted());
        assertEquals("List must be cleared when layout is started", 0, list3.size());
    }
}
