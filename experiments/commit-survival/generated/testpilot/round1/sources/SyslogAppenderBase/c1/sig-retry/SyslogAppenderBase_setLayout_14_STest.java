package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setLayout(Layout)}.
 */
public class SyslogAppenderBase_setLayout_14_STest {

    @Test
    public void testSetLayout() throws Exception {
        // Create a real‑method mock of the abstract SyslogAppenderBase for a concrete type (String)
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<String> appender = (SyslogAppenderBase<String>) Mockito.mock(
                SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Mock a Layout instance
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);

        // The layout field is declared in OutputStreamAppender, the superclass of SyslogAppenderBase
        Field layoutField = OutputStreamAppender.class.getDeclaredField("layout");
        layoutField.setAccessible(true);

        // 1. Set a non‑null layout and verify the private field is updated
        appender.setLayout(mockLayout);
        Object fieldValue = layoutField.get(appender);
        assertSame(
                "The layout field should reference the layout passed to setLayout",
                mockLayout,
                fieldValue);

        // 2. Set a null layout and verify the field becomes null
        appender.setLayout(null);
        Object nullFieldValue = layoutField.get(appender);
        assertNull(
                "The layout field should be null after setting a null layout",
                nullFieldValue);
    }
}
