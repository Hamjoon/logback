package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setLayout(Layout)}.
 */
public class SMTPAppenderBase_setLayout_47_STest {

    @Test
    public void testSetLayout() {
        // Arrange: create a real instance of the abstract class using a Mockito spy
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Create a mock Layout for a generic type
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);

        // Act: set the layout on the appender
        appender.setLayout(mockLayout);

        // Assert: the layout stored inside the appender is the same instance we passed
        assertSame("The layout should be stored unchanged", mockLayout, appender.getLayout());
    }
}
