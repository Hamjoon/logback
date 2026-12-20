package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringListAppender#setLayout(Layout)}.
 */
public class StringListAppender_setLayout_5_SBTest {

    @Test
    public void testSetLayout() {
        // -----------------------------------------------------------------
        // 1. Verify that a layout set via setLayout() is used when an event
        //    is appended.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.any())).thenReturn("formatted-output");

        StringListAppender<Object> appender = new StringListAppender<>();
        appender.setLayout(mockLayout);
        appender.start();                       // required for AppenderBase

        Object event = new Object();
        appender.doAppend(event);               // triggers layout usage

        // layout should have been invoked exactly once with the given event
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(event);

        // the formatted string produced by the layout must be stored
        assertEquals(1, appender.getStringList().size());
        assertEquals("formatted-output", appender.getStringList().get(0));

        // -----------------------------------------------------------------
        // 2. Verify behaviour when no layout is set (fallback to event.toString()).
        // -----------------------------------------------------------------
        appender.stop();
        StringListAppender<Object> appenderNoLayout = new StringListAppender<>();
        appenderNoLayout.start();

        Object anotherEvent = new Object();
        appenderNoLayout.doAppend(anotherEvent);

        // without a layout the appender should store the event's toString()
        assertEquals(1, appenderNoLayout.getStringList().size());
        assertEquals(anotherEvent.toString(), appenderNoLayout.getStringList().get(0));
    }
}
