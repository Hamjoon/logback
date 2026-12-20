package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.spi.ContextAwareImpl;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_characters_8_SBTest {

    /**
     * Helper that extracts the body text from a {@link BodyEvent} via reflection.
     * This avoids a direct call to {@code getBody()} which may not be present
     * in some versions of Logback.
     */
    private static String getBodyViaReflection(BodyEvent event) throws Exception {
        Field bodyField = BodyEvent.class.getDeclaredField("body");
        bodyField.setAccessible(true);
        return (String) bodyField.get(event);
    }

    @Test
    public void testCharacters() throws Exception {
        // Set up a recorder with a dummy context
        ContextBase context = new ContextBase();
        // ContextAwareImpl now requires a second argument (the origin object)
        ContextAwareImpl contextAware = new ContextAwareImpl(context, this);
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
        assertEquals("BodyEvent should contain the initial text",
                "hello", getBodyViaReflection(bodyEvent));

        // 3. Subsequent characters should be appended to the existing BodyEvent
        recorder.characters("world".toCharArray(), 0, 5);
        List<?> eventsAfterAppend = recorder.getSaxEventList();
        assertEquals("No new event should be added when appending", 1, eventsAfterAppend.size());
        BodyEvent appendedBodyEvent = (BodyEvent) eventsAfterAppend.get(0);
        assertEquals("BodyEvent should contain concatenated text",
                "helloworld", getBodyViaReflection(appendedBodyEvent));
    }
}
