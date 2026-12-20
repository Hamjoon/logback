package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_18_STest {

    @Test
    public void testAddInfo() throws Exception {
        // Arrange: create a recorder with a context
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(context);

        // Act: record an info event
        String testMessage = "Test info message";
        recorder.addInfo(testMessage);

        // Assert: the internal event list contains exactly one INFO event with the correct message
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> events = (List<SaxEvent>) eventListField.get(recorder);

        assertNotNull("Event list should not be null", events);
        assertEquals("Exactly one event should have been recorded", 1, events.size());

        SaxEvent recordedEvent = events.get(0);
        assertEquals("Recorded event should be of type INFOTYPE",
                SaxEvent.INFOTYPE, recordedEvent.getType());
        assertEquals("Recorded event message should match the supplied message",
                testMessage, recordedEvent.getBody());
    }
}
