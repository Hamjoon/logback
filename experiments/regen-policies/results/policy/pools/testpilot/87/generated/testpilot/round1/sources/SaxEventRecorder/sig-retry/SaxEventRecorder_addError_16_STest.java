package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_addError_16_STest {

    @Test
    public void testAddError() {
        // Arrange: create a fresh recorder with a minimal Context implementation
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Act: add an error message
        String errorMessage = "test error message";
        recorder.addError(errorMessage);

        // Assert: the recorder should contain exactly one SaxEvent of type ERROR
        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("There should be exactly one recorded event", 1, events.size());

        SaxEvent event = events.get(0);
        assertEquals("The recorded event type should be ERROR",
                SaxEvent.EventType.ERROR, event.getEventType());

        // The data stored in the event should be the error message we supplied
        assertEquals("The event data should match the error message",
                errorMessage, event.getData());
    }
}
