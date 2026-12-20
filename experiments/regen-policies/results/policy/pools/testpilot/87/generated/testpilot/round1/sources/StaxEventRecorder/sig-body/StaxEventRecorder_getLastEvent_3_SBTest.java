package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.StaxEventRecorder;
import ch.qos.logback.core.joran.event.stax.StaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StaxEventRecorder#getLastEvent()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>When no events have been recorded the method returns {@code null}.</li>
 *   <li>After recording one or more events the method returns the most recently recorded event.</li>
 * </ul>
 */
public class StaxEventRecorder_getLastEvent_3_SBTest {

    @Test
    public void testGetLastEvent() {
        // Create a fresh recorder
        StaxEventRecorder recorder = new StaxEventRecorder();

        // 1. No events recorded yet → should return null
        assertNull("Expected null when no events have been recorded", recorder.getLastEvent());

        // 2. Record a single event and verify it is returned
        StaxEvent firstEvent = Mockito.mock(StaxEvent.class);
        recorder.recordEvent(firstEvent);
        assertSame("The recorded single event should be returned as the last event",
                firstEvent, recorder.getLastEvent());

        // 3. Record a second event and verify the last one is returned
        StaxEvent secondEvent = Mockito.mock(StaxEvent.class);
        recorder.recordEvent(secondEvent);
        assertSame("After recording a second event, the last event should be the second one",
                secondEvent, recorder.getLastEvent());

        // 4. Ensure that the first event is no longer returned
        assertNotSame("The first event should no longer be the last event after a second event is recorded",
                firstEvent, recorder.getLastEvent());
    }
}
