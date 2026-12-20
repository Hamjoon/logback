package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#getLastEvent()}.
 */
public class SaxEventRecorder_getLastEvent_10_SBTest {

    @Test
    public void testGetLastEvent() {
        // Arrange: create a mock ContextAware (required by the recorder's constructor)
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventRecorder recorder = new SaxEventRecorder(mockContextAware);

        // 1. When no events have been recorded, getLastEvent() should return null.
        assertNull("Expected null when no events have been recorded", recorder.getLastEvent());

        // 2. Record a first event and verify it becomes the last event.
        SaxEvent firstEvent = Mockito.mock(SaxEvent.class);
        recorder.recordEvent(firstEvent);
        assertSame("The first recorded event should be returned as the last event",
                firstEvent, recorder.getLastEvent());

        // 3. Record a second event and verify it now supersedes the first as the last event.
        SaxEvent secondEvent = Mockito.mock(SaxEvent.class);
        recorder.recordEvent(secondEvent);
        assertSame("The most recently recorded event should be returned as the last event",
                secondEvent, recorder.getLastEvent());
    }
}
