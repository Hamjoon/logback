package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the behaviour of {@link StringListAppender#stop()}.
 */
public class StringListAppender_stop_2_STest {

    @Test
    public void testStop() {
        // Create a mock layout that returns a deterministic string for any event
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> layout = (Layout<ILoggingEvent>) Mockito.mock(Layout.class);
        ILoggingEvent event = Mockito.mock(ILoggingEvent.class);
        Mockito.when(layout.doLayout(event)).thenReturn("logged-message");

        // Initialise the appender
        StringListAppender appender = new StringListAppender();
        appender.setLayout(layout);
        appender.start();

        // Verify that the appender is started
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Append a single event and check that the message is stored
        appender.doAppend(event);
        assertThat("List should contain one entry after first append",
                appender.getStringList(), Matchers.hasSize(1));
        assertEquals("logged-message", appender.getStringList().get(0));

        // Stop the appender
        appender.stop();

        // After stop the internal list must be cleared and the appender must be stopped
        assertFalse("Appender should not be started after stop()", appender.isStarted());
        assertThat("List must be empty after stop()", appender.getStringList(), Matchers.empty());

        // Attempt to append another event – it must be ignored
        appender.doAppend(event);
        assertThat("List must remain empty after appending post‑stop", 
                appender.getStringList(), Matchers.empty());
    }
}
