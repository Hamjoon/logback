package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

public class SMTPAppenderBase_setLayout_47_SBTest {

    @Test
    public void testSetLayout() throws Exception {
        // Create a real‑method mock of the abstract SMTPAppenderBase
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Mock a Layout instance
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Invoke the method under test
        appender.setLayout(mockLayout);

        // Use reflection to read the private/protected 'layout' field
        Field layoutField = SMTPAppenderBase.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        Object storedLayout = layoutField.get(appender);

        // Verify that the layout field now references the mock we supplied
        assertSame("SMTPAppenderBase#setLayout should store the supplied layout", mockLayout, storedLayout);
    }
}
