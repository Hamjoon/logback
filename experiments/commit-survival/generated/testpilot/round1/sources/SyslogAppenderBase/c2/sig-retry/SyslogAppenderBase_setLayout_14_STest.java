package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setLayout_14_STest {

    @Test
    public void testSetLayout() {
        // create a mock Layout instance
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);

        // instantiate a minimal concrete SyslogAppenderBase
        SyslogAppenderBase<String> appender = new SyslogAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op – we only need the object for testing setLayout
            }

            @Override
            protected int getSeverityForEvent(String eventObject) {
                // return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // -----------------------------------------------------------------
        // 1. Verify the initial state (no layout assigned)
        // -----------------------------------------------------------------
        try {
            java.lang.reflect.Field layoutField = SyslogAppenderBase.class.getDeclaredField("layout");
            layoutField.setAccessible(true);
            assertNull("Layout should be null before setLayout()", layoutField.get(appender));
        } catch (Exception e) {
            fail("Unable to inspect initial layout field: " + e);
        }

        // -----------------------------------------------------------------
        // 2. Set a layout and verify that it is stored correctly
        // -----------------------------------------------------------------
        appender.setLayout(mockLayout);

        // Try to obtain the layout via a public getter if it exists,
        // otherwise fall back to direct field access.
        Layout<String> retrievedLayout = null;
        try {
            java.lang.reflect.Method getLayoutMethod = SyslogAppenderBase.class.getMethod("getLayout");
            //noinspection unchecked
            retrievedLayout = (Layout<String>) getLayoutMethod.invoke(appender);
        } catch (NoSuchMethodException ignored) {
            // No public getter – use reflection on the private field
            try {
                java.lang.reflect.Field layoutField = SyslogAppenderBase.class.getDeclaredField("layout");
                layoutField.setAccessible(true);
                //noinspection unchecked
                retrievedLayout = (Layout<String>) layoutField.get(appender);
            } catch (Exception e) {
                fail("Unable to retrieve layout after setLayout(): " + e);
            }
        } catch (Exception e) {
            fail("Invocation of getLayout() failed: " + e);
        }

        assertSame("The layout returned should be the same instance that was set", mockLayout, retrievedLayout);

        // -----------------------------------------------------------------
        // 3. Clear the layout by passing null and verify the field is cleared
        // -----------------------------------------------------------------
        appender.setLayout(null);
        try {
            java.lang.reflect.Field layoutField = SyslogAppenderBase.class.getDeclaredField("layout");
            layoutField.setAccessible(true);
            assertNull("Layout should be null after setting null", layoutField.get(appender));
        } catch (Exception e) {
            fail("Unable to inspect layout field after clearing: " + e);
        }
    }
}
