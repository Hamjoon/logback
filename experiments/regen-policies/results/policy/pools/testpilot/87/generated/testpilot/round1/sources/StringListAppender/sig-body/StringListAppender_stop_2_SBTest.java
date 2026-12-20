package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

public class StringListAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create and start the appender
        StringListAppender appender = new StringListAppender();
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Mock a logging event
        ILoggingEvent event = Mockito.mock(ILoggingEvent.class);
        Mockito.when(event.getFormattedMessage()).thenReturn("test-message");

        // Append an event and capture the size before stopping
        appender.doAppend(event);
        int sizeBeforeStop = appender.getList().size();

        // Stop the appender
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // Attempt to append another event after stop – the list size must not change
        appender.doAppend(event);
        List<String> listAfterStop = appender.getList();
        assertEquals("No new events should be recorded after stop()", sizeBeforeStop, listAfterStop.size());
    }
}
