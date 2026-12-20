package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class StaxEventRecorder_getEventList_2_SBTest {

    @Test
    public void testGetEventList() {
        // Create a mock Context required by the StaxEventRecorder constructor
        Context mockContext = Mockito.mock(Context.class);

        // Create a recorder instance with the mocked Context
        StaxEventRecorder recorder = new StaxEventRecorder(mockContext);

        // The internal list should be initially empty
        List<StaxEvent> firstCall = recorder.getEventList();
        assertNotNull("Event list must not be null", firstCall);
        assertTrue("Event list should be empty initially", firstCall.isEmpty());

        // Obtain the list a second time and verify it is the same instance
        List<StaxEvent> secondCall = recorder.getEventList();
        assertSame("Subsequent calls must return the same list instance", firstCall, secondCall);

        // Add a mocked StaxEvent to the list via the returned reference
        StaxEvent mockEvent = Mockito.mock(StaxEvent.class);
        boolean added = firstCall.add(mockEvent);
        assertTrue("Mock event should be added to the list", added);

        // Verify that the recorder now reports a size of 1 and contains the mock
        List<StaxEvent> afterAdd = recorder.getEventList();
        assertEquals("Event list size should be 1 after adding an event", 1, afterAdd.size());
        assertSame("The stored event should be the mock we added", mockEvent, afterAdd.get(0));
    }
}
