package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_characters_8_STest {

    @Test
    public void testCharacters() {
        // Arrange: create a recorder with a minimal Context implementation
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        char[] buffer = "HelloWorld".toCharArray(); // length 10

        // Act: record a slice of the buffer (characters 2..4 -> "llo")
        recorder.characters(buffer, 2, 3);

        // Assert: one event should have been recorded
        List<SaxEvent> events = recorder.getEventList();
        assertEquals("Exactly one event should be recorded", 1, events.size());

        SaxEvent event = events.get(0);
        // The event type must be CHARACTERS
        assertEquals("Event type must be CHARACTERS",
                SaxEvent.Type.CHARACTERS, event.getType());

        // The content stored in the event must match the sliced characters
        String expected = new String(buffer, 2, 3); // "llo"
        assertEquals("Recorded characters must match the supplied slice",
                expected, event.getValue());
    }
}
