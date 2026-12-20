package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StaxEventRecorder#getEventList()}.
 */
public class StaxEventRecorder_getEventList_2_STest {

    @Test
    public void testGetEventList() {
        // Mock a Context required by the StaxEventRecorder constructor
        Context mockContext = Mockito.mock(Context.class);

        // Create a fresh recorder with the mocked Context
        StaxEventRecorder recorder = new StaxEventRecorder(mockContext);

        // The event list should be empty initially
        assertTrue("Event list should be empty before any events are recorded",
                recorder.getEventList().isEmpty());

        // Create a mock StaxEvent and add it to the recorder
        StaxEvent mockEvent = Mockito.mock(StaxEvent.class);
        // The public API to record an event is `recordEvent`
        recorder.recordEvent(mockEvent);

        // Verify that the list now contains exactly the added event
        assertEquals("Event list should contain exactly one element after adding an event",
                1, recorder.getEventList().size());
        assertSame("The event stored in the list should be the same instance that was added",
                mockEvent, recorder.getEventList().get(0));
    }
}
