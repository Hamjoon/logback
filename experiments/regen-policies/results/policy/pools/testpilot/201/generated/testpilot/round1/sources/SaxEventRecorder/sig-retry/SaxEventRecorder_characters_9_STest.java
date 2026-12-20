package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_characters_9_STest {

    @Test
    public void testCharacters() throws Exception {
        // Arrange – create a recorder with a dummy ContextAware
        ContextBase context = new ContextBase();
        // ContextAwareImpl is not needed for the recorder constructor, but we keep it
        // to illustrate a realistic usage scenario.
        ContextAwareImpl ca = new ContextAwareImpl(context, "testRecorder");
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Act – record a slice of characters
        char[] chars = "HelloWorld".toCharArray(); // "HelloWorld"
        recorder.characters(chars, 5, 5); // should record "World"

        // Use reflection to obtain the private event list
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> events = (List<Object>) eventListField.get(recorder);

        // Assert – one event has been recorded
        assertEquals("Exactly one event should be recorded", 1, events.size());

        // The recorded event must be a CharactersEvent
        Class<?> charactersEventClass = Class.forName(
                "ch.qos.logback.core.joran.event.SaxEventRecorder$CharactersEvent");
        Object charactersEvent = events.get(0);
        assertTrue("Recorded event should be a CharactersEvent",
                charactersEventClass.isInstance(charactersEvent));

        // Verify that the stored character data matches the expected slice
        Method getDataMethod = charactersEventClass.getDeclaredMethod("getData");
        getDataMethod.setAccessible(true);
        String data = (String) getDataMethod.invoke(charactersEvent);
        assertEquals("World", data);

        // Act – call characters with zero length (should not create a new event)
        recorder.characters(chars, 0, 0);

        // The event list size must remain unchanged
        assertEquals("Zero‑length characters call must not add an event",
                1, events.size());
    }
}
