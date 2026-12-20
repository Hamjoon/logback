package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code start()} method of {@link StringListAppender}.
 *
 * The method should:
 * <ul>
 *   <li>clear the internal string list</li>
 *   <li>do nothing (i.e. not become started) when {@code layout} is {@code null}</li>
 *   <li>delegate to {@code super.start()} (which marks the appender as started) when a non‑null,
 *       already‑started layout is present.</li>
 * </ul>
 */
public class StringListAppender_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // 1. When layout is null the appender must NOT start and must clear the list
        // -----------------------------------------------------------------
        StringListAppender appender = new StringListAppender();

        // inject a non‑empty list via reflection
        Field listField = StringListAppender.class.getDeclaredField("strList");
        listField.setAccessible(true);
        List<String> initialList = new ArrayList<>(Arrays.asList("first", "second"));
        listField.set(appender, initialList);

        // ensure layout is null (default) and invoke start()
        Field layoutField = StringListAppender.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        layoutField.set(appender, null);

        appender.start();

        // the internal list must be cleared
        @SuppressWarnings("unchecked")
        List<String> afterStartList = (List<String>) listField.get(appender);
        assertTrue("String list should be cleared when layout is null", afterStartList.isEmpty());

        // the appender must NOT be marked as started
        assertFalse("Appender should not be started when layout is null", appender.isStarted());

        // -----------------------------------------------------------------
        // 2. When a started layout is present the appender must start and clear the list
        // -----------------------------------------------------------------
        // reset the list with data again
        initialList = new ArrayList<>(Arrays.asList("alpha", "beta"));
        listField.set(appender, initialList);

        // create a mock Layout that reports itself as started
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.isStarted()).thenReturn(true);

        // inject the mock layout
        layoutField.set(appender, mockLayout);

        appender.start();

        // list must be cleared again
        afterStartList = (List<String>) listField.get(appender);
        assertTrue("String list should be cleared when layout is started", afterStartList.isEmpty());

        // appender must now be started (super.start() was invoked)
        assertTrue("Appender should be started when layout is non‑null and started", appender.isStarted());
    }
}
