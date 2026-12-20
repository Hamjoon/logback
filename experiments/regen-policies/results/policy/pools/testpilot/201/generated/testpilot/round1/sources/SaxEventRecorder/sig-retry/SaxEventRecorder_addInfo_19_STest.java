package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_addInfo_19_STest {

    /**
     * Utility method that uses reflection to obtain the internal list of recorded {@link SaxEvent}s.
     * The {@code SaxEventRecorder} class does not expose this list via a public accessor in the
     * version of Logback used for the kata, therefore we need to reach into the private field.
     */
    @SuppressWarnings("unchecked")
    private static List<SaxEvent> getRecordedEvents(SaxEventRecorder recorder) throws Exception {
        // The field name in Logback's SaxEventRecorder is "saxEvents".
        // If the implementation changes, this method will still fail fast, making the test
        // easier to adapt.
        Field eventsField = SaxEventRecorder.class.getDeclaredField("saxEvents");
        eventsField.setAccessible(true);
        return (List<SaxEvent>) eventsField.get(recorder);
    }

    @Test
    public void testAddInfo() throws Exception {
        // Arrange: create a recorder with a simple context
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Pre‑condition: the recorder should start with no events
        List<SaxEvent> before = getRecordedEvents(recorder);
        assertTrue("Recorder should be empty before addInfo()", before.isEmpty());

        // Act: add an info message
        String testMessage = "sample info message";
        recorder.addInfo(testMessage);

        // Assert: exactly one event has been recorded
        List<SaxEvent> events = getRecordedEvents(recorder);
        assertEquals("One event should have been recorded", 1, events.size());

        // Assert: the recorded event is an InfoEvent (class name ends with "InfoEvent")
        SaxEvent event = events.get(0);
        assertTrue("Recorded event should be an InfoEvent",
                event.getClass().getSimpleName().endsWith("InfoEvent"));

        // Assert: the recorded event contains the original message.
        // The concrete InfoEvent class defines a getMessage() method; we obtain it via reflection
        // to avoid a direct compile‑time dependency on the class.
        try {
            // Try the conventional getter first
            String message = (String) event.getClass().getMethod("getMessage").invoke(event);
            assertEquals("InfoEvent should contain the original message", testMessage, message);
        } catch (NoSuchMethodException e) {
            // Fallback: inspect a possible "message" field directly
            Field msgField = event.getClass().getDeclaredField("message");
            msgField.setAccessible(true);
            String message = (String) msgField.get(event);
            assertEquals("InfoEvent should contain the original message", testMessage, message);
        }
    }
}
