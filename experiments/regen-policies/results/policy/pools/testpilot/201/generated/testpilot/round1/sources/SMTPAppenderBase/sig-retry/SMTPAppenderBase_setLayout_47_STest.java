package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setLayout_47_STest {

    @Test
    public void testSetLayout() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for testing
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Return a dummy layout; its content type is not used in this test
                @SuppressWarnings("unchecked")
                Layout<Object> dummy = (Layout<Object>) Mockito.mock(Layout.class);
                Mockito.when(dummy.getContentType()).thenReturn("text/plain");
                return dummy;
            }
        };

        // Mock a Layout and stub its getContentType() method
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.getContentType()).thenReturn("text/html");

        // Invoke the method under test
        appender.setLayout(mockLayout);

        // Verify that the private 'layout' field was set correctly
        Field layoutField = SMTPAppenderBase.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        Object actualLayout = layoutField.get(appender);
        assertSame("Layout should be stored in the appender", mockLayout, actualLayout);

        // Verify that the private 'contentType' field reflects the layout's content type
        Field contentTypeField = SMTPAppenderBase.class.getDeclaredField("contentType");
        contentTypeField.setAccessible(true);
        String actualContentType = (String) contentTypeField.get(appender);
        assertEquals("Content type should be taken from the layout", "text/html", actualContentType);
    }
}
