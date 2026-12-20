package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEventRecorder;
import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StaxEventRecorder#getLastEvent()}.
 */
public class StaxEventRecorder_getLastEvent_3_SBTest {

    @Test
    public void testGetLastEvent() {
        // Create a recorder instance.
        StaxEventRecorder recorder = new StaxEventRecorder();

        // When no events have been recorded the method must return {@code null}.
        assertNull("Expected null when no events have been recorded", recorder.getLastEvent());

        // Create two distinct mock events.
        StaxEvent firstEvent = Mockito.mock(StaxEvent.class);
        StaxEvent secondEvent = Mockito.mock(StaxEvent.class);

        // Record the first event and verify it becomes the last event.
        recorder.recordEvent(firstEvent);
        assertSame("The recorded first event should be returned as the last event",
                firstEvent, recorder.getLastEvent());

        // Record a second event and verify the last event is now the second one.
        recorder.recordEvent(secondEvent);
        assertSame("After recording a second event, it should be returned as the last event",
                secondEvent, recorder.getLastEvent());
    }
}
