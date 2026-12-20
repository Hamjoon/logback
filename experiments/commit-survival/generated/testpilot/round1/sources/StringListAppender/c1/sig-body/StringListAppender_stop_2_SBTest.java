package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import ch.qos.logback.classic.spi.ILoggingEvent;

public class StringListAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create and start the appender
        StringListAppender<ILoggingEvent> appender = new StringListAppender<>();
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Append first event
        ILoggingEvent event1 = Mockito.mock(ILoggingEvent.class);
        Mockito.when(event1.getFormattedMessage()).thenReturn("first");
        appender.doAppend(event1);
        assertEquals("List should contain one entry after first append", 1, appender.getList().size());

        // Stop the appender
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());

        // Attempt to append after stop – should be ignored
        ILoggingEvent event2 = Mockito.mock(ILoggingEvent.class);
        Mockito.when(event2.getFormattedMessage()).thenReturn("second");
        appender.doAppend(event2);
        assertEquals("List size should remain unchanged after stop", 1, appender.getList().size());

        // Stopping again must not change state or throw
        appender.stop();
        assertFalse("Appender should remain stopped after second stop", appender.isStarted());
    }
}
