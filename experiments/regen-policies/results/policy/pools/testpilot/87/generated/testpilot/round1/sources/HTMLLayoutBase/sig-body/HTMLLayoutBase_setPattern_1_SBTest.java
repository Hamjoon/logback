package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setPattern_1_SBTest {

    @Test
    public void testSetPattern() {
        // Arrange – create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // a mock Context is sufficient – HTMLLayout only stores it
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Act – set a simple pattern and start the layout
        String pattern = "%msg";
        layout.setPattern(pattern);
        layout.start();

        // Assert – the pattern is stored correctly
        assertEquals("Pattern should be stored unchanged", pattern, layout.getPattern());

        // Arrange – a mock logging event that returns a known message
        ILoggingEvent event = Mockito.mock(ILoggingEvent.class);
        Mockito.when(event.getMessage()).thenReturn("TestMessage");

        // Act – format the event using the layout
        String result = layout.doLayout(event);

        // Assert – the resulting HTML contains the message from the event
        assertNotNull("Resulting layout string must not be null", result);
        assertTrue("Result should contain the logged message",
                result.contains("TestMessage"));
    }
}
