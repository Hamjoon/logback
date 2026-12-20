package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} method of {@link StringListAppender}.
 */
public class StringListAppender_stop_2_STest {

    @Test
    public void testStop() {
        // Create the appender under test
        StringListAppender appender = new StringListAppender();

        // Mock a Layout that simply returns a constant string for any event
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(Mockito.any(ILoggingEvent.class))).thenReturn("formatted-message");
        appender.setLayout(layout);

        // Start the appender – it must be started before it can accept events
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Mock a logging event
        ILoggingEvent event = Mockito.mock(ILoggingEvent.class);

        // Append the event; the layout will turn it into the constant string above
        appender.doAppend(event);
        assertEquals("Appender should contain exactly one formatted message", 1, appender.getStringList().size());
        assertEquals("formatted-message", appender.getStringList().get(0));

        // Invoke stop()
        appender.stop();

        // After stop, the internal list must be cleared and the appender must be stopped
        assertTrue("String list should be cleared after stop()", appender.getStringList().isEmpty());
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
