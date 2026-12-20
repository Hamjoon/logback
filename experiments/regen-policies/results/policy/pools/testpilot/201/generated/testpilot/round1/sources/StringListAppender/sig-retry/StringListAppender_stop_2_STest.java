package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests the behaviour of {@link StringListAppender#stop()}.
 * The expectation is that {@code stop()} clears the internal list of
 * captured strings and marks the appender as not started.
 *
 * This version of the test avoids a direct dependency on
 * {@code ch.qos.logback.classic.spi.ILoggingEvent} (which may not be on the
 * class‑path) and accesses the captured list via reflection so that it works
 * with any concrete implementation of {@code StringListAppender} that provides
 * either a {@code getStringList()} or a {@code getList()} method.
 */
public class StringListAppender_stop_2_STest {

    /**
     * Retrieves the internal list of captured strings from the given appender.
     * The method first tries to call {@code getStringList()}, falling back to
     * {@code getList()} if the former is not present.
     */
    @SuppressWarnings("unchecked")
    private List<String> getCapturedStrings(StringListAppender appender) {
        try {
            Method m = appender.getClass().getMethod("getStringList");
            return (List<String>) m.invoke(appender);
        } catch (NoSuchMethodException e) {
            // try the alternative name used in some Logback versions
            try {
                Method m = appender.getClass().getMethod("getList");
                return (List<String>) m.invoke(appender);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to locate a method returning the captured string list", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke method returning the captured string list", e);
        }
    }

    @Test
    public void testStop() {
        // -----------------------------------------------------------------
        // Arrange – create the appender, a mock layout and a mock event
        // -----------------------------------------------------------------
        StringListAppender appender = new StringListAppender();

        // Use a raw Layout mock to avoid the need for ILoggingEvent type
        @SuppressWarnings("unchecked")
        Layout layout = Mockito.mock(Layout.class);
        // The layout will always return the same formatted string
        Mockito.when(layout.doLayout(Mockito.any())).thenReturn("formatted-message");
        appender.setLayout(layout);

        // The appender must be started before it can accept events
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Use a generic Object as the logging event; we invoke doAppend via a raw cast
        Object event = new Object();

        // -----------------------------------------------------------------
        // Act – append a single event and then stop the appender
        // -----------------------------------------------------------------
        // AppenderBase's doAppend method is generic; casting to the raw type
        // lets us call it with an Object without needing ILoggingEvent.
        ((AppenderBase) appender).doAppend(event);

        // Verify that the formatted message was added to the internal list
        List<String> captured = getCapturedStrings(appender);
        assertThat("One message should have been captured", captured, Matchers.hasSize(1));
        assertThat("Captured message should be the one produced by the layout",
                captured.get(0), Matchers.equalTo("formatted-message"));

        // Now stop the appender
        appender.stop();

        // -----------------------------------------------------------------
        // Assert – the internal list must be cleared and the appender not started
        // -----------------------------------------------------------------
        assertFalse("Appender should not be started after stop()", appender.isStarted());
        List<String> afterStop = getCapturedStrings(appender);
        assertThat("Internal list must be empty after stop()", afterStop, Matchers.empty());
    }
}
