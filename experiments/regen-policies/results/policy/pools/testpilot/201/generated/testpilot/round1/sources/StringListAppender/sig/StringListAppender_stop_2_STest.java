package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests the behaviour of {@link StringListAppender#stop()}.
 * The expectation is that {@code stop()} clears the internal list of
 * captured strings and marks the appender as not started.
 */
public class StringListAppender_stop_2_STest {

    @Test
    public void testStop() {
        // -----------------------------------------------------------------
        // Arrange – create the appender, a mock layout and a mock event
        // -----------------------------------------------------------------
        StringListAppender appender = new StringListAppender();

        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> layout = Mockito.mock(Layout.class);
        // The layout will always return the same formatted string
        Mockito.when(layout.doLayout(Mockito.any(ILoggingEvent.class))).thenReturn("formatted-message");
        appender.setLayout(layout);

        // The appender must be started before it can accept events
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        ILoggingEvent event = Mockito.mock(ILoggingEvent.class);
        // -----------------------------------------------------------------
        // Act – append a single event and then stop the appender
        // -----------------------------------------------------------------
        appender.doAppend(event);

        // Verify that the formatted message was added to the internal list
        List<String> captured = appender.getStringList();
        assertThat("One message should have been captured", captured, Matchers.hasSize(1));
        assertThat("Captured message should be the one produced by the layout",
                captured.get(0), Matchers.equalTo("formatted-message"));

        // Now stop the appender
        appender.stop();

        // -----------------------------------------------------------------
        // Assert – the internal list must be cleared and the appender not started
        // -----------------------------------------------------------------
        assertFalse("Appender should not be started after stop()", appender.isStarted());
        assertThat("Internal list must be empty after stop()", appender.getStringList(),
                Matchers.empty());
    }
}
