package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import static org.mockito.Mockito.*;

public class StringListAppender_setLayout_5_STest {

    @Test
    public void testSetLayout() {
        // Create the appender under test
        StringListAppender appender = new StringListAppender();

        // Mock a Layout that will be injected
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> mockLayout = mock(Layout.class);

        // Prepare a mock logging event
        ILoggingEvent mockEvent = mock(ILoggingEvent.class);

        // Define the behaviour of the layout
        when(mockLayout.doLayout(mockEvent)).thenReturn("formatted-event");

        // Inject the layout
        appender.setLayout(mockLayout);

        // The appender must be started before it can accept events
        appender.start();

        // Append the mock event
        appender.doAppend(mockEvent);

        // Retrieve the internal list of formatted strings
        List<String> captured = appender.getStringList();

        // Verify that the layout was used exactly once
        verify(mockLayout, times(1)).doLayout(mockEvent);

        // Assert that the list contains the formatted string produced by the layout
        assertEquals("The appender should contain exactly one formatted entry", 1, captured.size());
        assertEquals("formatted-event", captured.get(0));
    }
}
