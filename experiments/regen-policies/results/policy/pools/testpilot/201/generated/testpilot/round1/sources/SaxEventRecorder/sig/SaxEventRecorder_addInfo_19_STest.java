package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.InfoEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_STest {

    @Test
    public void testAddInfo() {
        // Arrange: create a recorder with a simple context
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Pre‑condition: the recorder should start with no events
        assertTrue("Recorder should be empty before addInfo()", recorder.getSaxEvents().isEmpty());

        // Act: add an info message
        String testMessage = "sample info message";
        recorder.addInfo(testMessage);

        // Assert: exactly one event has been recorded
        List<SaxEvent> events = recorder.getSaxEvents();
        assertEquals("One event should have been recorded", 1, events.size());

        // Assert: the recorded event is an InfoEvent with the correct message
        SaxEvent event = events.get(0);
        assertTrue("Recorded event should be an InfoEvent", event instanceof InfoEvent);
        InfoEvent infoEvent = (InfoEvent) event;
        assertEquals("InfoEvent should contain the original message", testMessage, infoEvent.getMessage());
    }
}
