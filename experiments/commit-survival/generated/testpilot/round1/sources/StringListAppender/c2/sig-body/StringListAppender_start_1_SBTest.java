package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StringListAppender_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // Scenario 1: layout is null → start() should clear the list
        //               but must NOT mark the appender as started.
        // -------------------------------------------------
        StringListAppender appenderNoLayout = new StringListAppender();

        // inject a non‑empty list into the private field "strList"
        List<String> listNoLayout = new ArrayList<>();
        listNoLayout.add("first");
        listNoLayout.add("second");
        Field strListField = StringListAppender.class.getDeclaredField("strList");
        strListField.setAccessible(true);
        strListField.set(appenderNoLayout, listNoLayout);

        // layout is left as null (default)
        appenderNoLayout.start();

        // the list must be cleared
        assertTrue("strList should be cleared when layout is null", listNoLayout.isEmpty());
        // the appender must NOT be started
        assertFalse("Appender must not be started when layout is null", appenderNoLayout.isStarted());

        // -------------------------------------------------
        // Scenario 2: layout is present and already started → start()
        //               should clear the list and start the appender.
        // -------------------------------------------------
        StringListAppender appenderWithLayout = new StringListAppender();

        // inject a non‑empty list
        List<String> listWithLayout = new ArrayList<>();
        listWithLayout.add("only");
        strListField.set(appenderWithLayout, listWithLayout);

        // create a mock Layout that reports itself as started
        Layout<?> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.isStarted()).thenReturn(true);

        // inject the mock layout into the private field "layout"
        Field layoutField = StringListAppender.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        layoutField.set(appenderWithLayout, mockLayout);

        // invoke start()
        appenderWithLayout.start();

        // the list must be cleared
        assertTrue("strList should be cleared when layout is started", listWithLayout.isEmpty());
        // the appender must be started
        assertTrue("Appender should be started when layout is started", appenderWithLayout.isStarted());
    }
}
