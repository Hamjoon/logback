package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.SaxEvent;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_addError_16_STest {

    @Test
    public void testAddError() {
        // Arrange: create a fresh recorder
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Act: add an error message
        String errorMessage = "test error message";
        recorder.addError(errorMessage);

        // Assert: the recorder should contain exactly one SaxEvent of type ERROR
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("There should be exactly one recorded event", 1, events.size());

        SaxEvent event = events.get(0);
        assertEquals("The recorded event type should be ERROR",
                SaxEvent.EventType.ERROR, event.getType());

        // The data stored in the event should be the error message we supplied
        assertEquals("The event data should match the error message",
                errorMessage, event.getData());
    }
}
