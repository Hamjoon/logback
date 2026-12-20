package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the behaviour of {@link StringListAppender#stop()}.
 * The test verifies that after stopping the appender:
 * <ul>
 *   <li>the appender reports {@code isStarted() == false}</li>
 *   <li>subsequent calls to {@code doAppend} do not add new entries to the internal list</li>
 * </ul>
 */
public class StringListAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create a mock layout that returns a deterministic string for any event
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.any(ILoggingEvent.class))).thenReturn("formatted-message");

        // Instantiate the appender and configure it
        StringListAppender<ILoggingEvent> appender = new StringListAppender<>();
        appender.setLayout(mockLayout);
        appender.start();

        // Verify that the appender is started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Append a mock logging event
        ILoggingEvent mockEvent = Mockito.mock(ILoggingEvent.class);
        appender.doAppend(mockEvent);

        // The internal list should contain exactly one formatted message
        assertThat(appender.getList(), Matchers.contains("formatted-message"));

        // Stop the appender
        appender.stop();

        // After stop the appender must report not started
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // Attempt to append another event after stop
        appender.doAppend(mockEvent);

        // The list must remain unchanged (still only one entry)
        assertThat(appender.getList(), Matchers.hasSize(1));
        assertThat(appender.getList(), Matchers.contains("formatted-message"));
    }
}
