package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setLayout_47_SBTest {

    @Test
    public void testSetLayout() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<String> appender = new SMTPAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for testing
            }

            @Override
            protected Layout<String> makeNewToPatternLayout(String pattern) {
                // No‑op for testing – returning null is acceptable for this test
                return null;
            }
        };

        // Mock a Layout instance
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // Set the layout and verify that the internal field is updated
        appender.setLayout(mockLayout);
        try {
            Field layoutField = SMTPAppenderBase.class.getDeclaredField("layout");
            layoutField.setAccessible(true);
            assertSame("Layout should be set to the mock instance", mockLayout, layoutField.get(appender));
        } catch (Exception e) {
            fail("Reflection error while checking layout field: " + e);
        }

        // Set the layout to null and verify that the field is cleared
        appender.setLayout(null);
        try {
            Field layoutField = SMTPAppenderBase.class.getDeclaredField("layout");
            layoutField.setAccessible(true);
            assertNull("Layout should be null after setting null", layoutField.get(appender));
        } catch (Exception e) {
            fail("Reflection error while checking layout field after null assignment: " + e);
        }
    }
}
