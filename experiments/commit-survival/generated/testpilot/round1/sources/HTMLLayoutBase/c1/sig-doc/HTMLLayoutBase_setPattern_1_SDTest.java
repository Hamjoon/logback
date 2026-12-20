package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.html.HTMLLayout;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#setPattern(String)}.
 */
public class HTMLLayoutBase_setPattern_1_SDTest {

    @Test
    public void testSetPattern() throws ScanException {
        // Arrange: create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();
        Context ctx = new ContextBase();
        layout.setContext(ctx);

        // Act: set a simple pattern that only prints the message
        layout.setPattern("%msg");
        layout.start(); // triggers compilation of the pattern

        // Create a mock logging event with a known message
        ILoggingEvent event = Mockito.mock(ILoggingEvent.class);
        Mockito.when(event.getFormattedMessage()).thenReturn("Hello‑World");
        Mockito.when(event.getTimeStamp()).thenReturn(System.currentTimeMillis());
        Mockito.when(event.getThreadName()).thenReturn("main");
        Mockito.when(event.getLoggerName()).thenReturn("test.logger");
        Mockito.when(event.getLevel()).thenReturn(null);
        Mockito.when(event.getThrowableProxy()).thenReturn(null);

        // Exercise: format the event
        String html = layout.doLayout(event);

        // Assert: the resulting HTML contains the message supplied by the pattern
        assertThat(html, containsString("Hello‑World"));
    }
}
