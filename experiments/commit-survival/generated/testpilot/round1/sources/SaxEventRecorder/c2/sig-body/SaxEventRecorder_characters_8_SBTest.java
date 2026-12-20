package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_characters_8_SBTest {

    @Test
    public void testCharacters() throws Exception {
        // --------------------------------------------------------------------
        // 1. Recorder with no prior events – a non‑space character string should
        //    create a new BodyEvent.
        // --------------------------------------------------------------------
        ContextAwareImpl ca = new ContextAwareImpl(new ContextBase());
        SaxEventRecorder recorder = new SaxEventRecorder(ca);

        char[] hello = "hello".toCharArray();
        recorder.characters(hello, 0, hello.length);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("Exactly one event should have been recorded", 1, events.size());
        assertTrue("The recorded event must be a BodyEvent", events.get(0) instanceof BodyEvent);
        BodyEvent be = (BodyEvent) events.get(0);
        assertEquals("BodyEvent should contain the supplied text", "hello", be.getBody());

        // --------------------------------------------------------------------
        // 2. Subsequent characters call – should append to the existing BodyEvent.
        // --------------------------------------------------------------------
        char[] world = "world".toCharArray();
        recorder.characters(world, 0, world.length);

        // Still only one event, but its body should be concatenated.
        events = recorder.getSaxEventList();
        assertEquals("No new event should be added when appending to BodyEvent", 1, events.size());
        be = (BodyEvent) events.get(0);
        assertEquals("BodyEvent should contain concatenated text", "helloworld", be.getBody());

        // --------------------------------------------------------------------
        // 3. Space‑only characters when the previous event *is* a BodyEvent
        //    should be appended (the implementation does not filter them in this case).
        // --------------------------------------------------------------------
        char[] spaces = "   ".toCharArray();
        recorder.characters(spaces, 0, spaces.length);

        events = recorder.getSaxEventList();
        assertEquals("Still a single BodyEvent after space‑only characters", 1, events.size());
        be = (BodyEvent) events.get(0);
        assertEquals("Spaces should be appended to the body", "helloworld   ", be.getBody());

        // --------------------------------------------------------------------
        // 4. Space‑only characters when the previous event is NOT a BodyEvent
        //    should be ignored.
        // --------------------------------------------------------------------
        // Create a fresh recorder to avoid interference from previous BodyEvent.
        recorder = new SaxEventRecorder(ca);
        // Simulate a start element – this adds a StartEvent (not a BodyEvent).
        recorder.startElement("dummy", null, null);
        // Verify that the last event is indeed a StartEvent.
        assertTrue(recorder.getLastEvent() instanceof StartEvent);

        // Now feed space‑only characters.
        recorder.characters(spaces, 0, spaces.length);

        // The event list should contain only the StartEvent; no BodyEvent added.
        events = recorder.getSaxEventList();
        assertEquals("Only the StartEvent should be present", 1, events.size());
        assertTrue("The sole event must be a StartEvent", events.get(0) instanceof StartEvent);
    }
}
