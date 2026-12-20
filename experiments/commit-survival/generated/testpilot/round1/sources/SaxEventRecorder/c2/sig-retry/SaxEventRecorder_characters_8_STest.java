package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_characters_8_STest {

    @Test
    public void testCharacters() {
        // Arrange – create a recorder with a minimal ContextAware implementation
        Context context = new ContextBase();
        // ContextAwareImpl requires a Context and an owner object
        ContextAwareImpl contextAware = new ContextAwareImpl(context, new Object());
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // Act – feed a character array and record a slice ("World")
        char[] data = "Hello World".toCharArray();
        recorder.characters(data, 6, 5); // start at index 6, length 5 → "World"

        // Assert – exactly one event recorded and it is a CharactersEvent with the expected value
        List<SaxEventRecorder.Event> events = recorder.getEventList();
        assertEquals("Exactly one event should be recorded", 1, events.size());

        SaxEventRecorder.Event event = events.get(0);
        assertTrue("Recorded event must be a CharactersEvent", event instanceof SaxEventRecorder.CharactersEvent);

        SaxEventRecorder.CharactersEvent charactersEvent = (SaxEventRecorder.CharactersEvent) event;
        assertEquals("World", charactersEvent.getValue());
    }
}
