package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.stax.StaxEvent;
import ch.qos.logback.core.joran.event.stax.StaxEventRecorder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StaxEventRecorder#getLastEvent()}.
 */
public class StaxEventRecorder_getLastEvent_3_SBTest {

    @Test
    public void testGetLastEvent() {
        // Arrange: create a recorder and give it a context (required for internal init)
        StaxEventRecorder recorder = new StaxEventRecorder();
        recorder.setContext(new ContextBase());

        // Act & Assert: when no events have been recorded the method must return null
        assertNull("Expected null when no events have been recorded", recorder.getLastEvent());

        // Create two distinct mock StaxEvent instances
        StaxEvent firstEvent = Mockito.mock(StaxEvent.class);
        StaxEvent secondEvent = Mockito.mock(StaxEvent.class);

        // Record the first event and verify it becomes the last event
        recorder.recordEvent(firstEvent);
        assertSame("The first recorded event should be returned as the last event",
                firstEvent, recorder.getLastEvent());

        // Record a second event and verify the last event is now the second one
        recorder.recordEvent(secondEvent);
        assertSame("After recording a second event, the last event should be the second one",
                secondEvent, recorder.getLastEvent());
    }
}
