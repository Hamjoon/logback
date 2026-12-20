package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.spi.ContextAwareImpl;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_characters_8_SBTest {

    @Test
    public void testCharacters() {
        // Set up a recorder with a dummy context
        ContextBase context = new ContextBase();
        ContextAwareImpl contextAware = new ContextAwareImpl(context);
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // 1. Space‑only text should be ignored when there is no preceding BodyEvent
        recorder.characters(new char[]{' ', ' ', ' '}, 0, 3);
        List<?> eventsAfterSpace = recorder.getSaxEventList();
        assertTrue("Space‑only text must not create an event", eventsAfterSpace.isEmpty());

        // 2. First non‑space text creates a BodyEvent
        recorder.characters("hello".toCharArray(), 0, 5);
        List<?> events = recorder.getSaxEventList();
        assertEquals("Exactly one event should be recorded", 1, events.size());
        assertTrue("The recorded event must be a BodyEvent", events.get(0) instanceof BodyEvent);
        BodyEvent bodyEvent = (BodyEvent) events.get(0);
        assertEquals("BodyEvent should contain the initial text", "hello", bodyEvent.getBody());

        // 3. Subsequent characters should be appended to the existing BodyEvent
        recorder.characters("world".toCharArray(), 0, 5);
        List<?> eventsAfterAppend = recorder.getSaxEventList();
        assertEquals("No new event should be added when appending", 1, eventsAfterAppend.size());
        BodyEvent appendedBodyEvent = (BodyEvent) eventsAfterAppend.get(0);
        assertEquals("BodyEvent should contain concatenated text", "helloworld", appendedBodyEvent.getBody());
    }
}
