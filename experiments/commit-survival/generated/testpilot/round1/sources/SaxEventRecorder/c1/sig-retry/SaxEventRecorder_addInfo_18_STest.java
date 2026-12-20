package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_18_STest {

    @Test
    public void testAddInfo() throws Exception {
        // Arrange: create a recorder with a context
        Context context = new ContextBase();

        // SaxEventRecorder does not have a no‑arg constructor in recent Logback versions.
        // Use the constructor that accepts a Context (the most common one).
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Act: record an info event
        String testMessage = "Test info message";
        recorder.addInfo(testMessage);

        // -----------------------------------------------------------------
        // Retrieve the internal list of recorded events.
        // Some Logback versions expose it via a public getter, others keep it
        // private. We first try the public getter; if it does not exist we fall
        // back to reflection.
        // -----------------------------------------------------------------
        List<SaxEvent> events;
        try {
            // public API (available in newer releases)
            events = recorder.getEventList();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // fallback to reflection on the private field "eventList"
            Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
            eventListField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<SaxEvent> tmp = (List<SaxEvent>) eventListField.get(recorder);
            events = tmp;
        }

        // -----------------------------------------------------------------
        // Basic sanity checks on the collected events.
        // -----------------------------------------------------------------
        assertNotNull("Event list should not be null", events);
        assertEquals("Exactly one event should have been recorded", 1, events.size());

        SaxEvent recordedEvent = events.get(0);

        // -----------------------------------------------------------------
        // Determine the constant that represents an INFO event.
        // Different Logback versions use either INFOTYPE or INFO.
        // -----------------------------------------------------------------
        int expectedInfoType;
        try {
            Field infoConst = SaxEvent.class.getDeclaredField("INFOTYPE");
            infoConst.setAccessible(true);
            expectedInfoType = (int) infoConst.get(null);
        } catch (NoSuchFieldException nsfe) {
            // fallback to a field named INFO
            Field infoConst = SaxEvent.class.getDeclaredField("INFO");
            infoConst.setAccessible(true);
            expectedInfoType = (int) infoConst.get(null);
        }

        // -----------------------------------------------------------------
        // Extract the actual type and body from the recorded SaxEvent.
        // Use reflection to stay independent of the exact accessor names.
        // -----------------------------------------------------------------
        Field typeField = SaxEvent.class.getDeclaredField("type");
        typeField.setAccessible(true);
        int actualType = (int) typeField.get(recordedEvent);

        Field bodyField = SaxEvent.class.getDeclaredField("body");
        bodyField.setAccessible(true);
        Object actualBody = bodyField.get(recordedEvent);

        // -----------------------------------------------------------------
        // Verify that the recorded event matches the expectations.
        // -----------------------------------------------------------------
        assertEquals("Recorded event should be of type INFOTYPE/INFO",
                expectedInfoType, actualType);
        assertEquals("Recorded event message should match the supplied message",
                testMessage, actualBody);
    }
}
