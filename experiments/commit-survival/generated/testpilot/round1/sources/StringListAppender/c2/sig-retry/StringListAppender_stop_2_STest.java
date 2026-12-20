package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.testUtil.StringListAppender;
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
        // Arrange – create a mock layout that returns a deterministic string
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.any(Object.class))).thenReturn("logged-message");

        // Create the appender and wire the mock layout
        StringListAppender<Object> appender = new StringListAppender<>();
        appender.setLayout(mockLayout);
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Append a single event
        Object mockEvent = new Object();
        appender.doAppend(mockEvent);
        assertThat("List should contain one entry after append", appender.getStringList(), Matchers.hasSize(1));

        // Act – stop the appender
        appender.stop();

        // Assert – the internal list must be cleared and the appender must be stopped
        assertThat("List should be empty after stop()", appender.getStringList(), Matchers.empty());
        assertFalse("Appender should no longer be started after stop()", appender.isStarted());
    }
}
