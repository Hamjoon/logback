package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_characters_8_SBTest {

    /**
     * Helper that extracts the body text from a {@link BodyEvent} via reflection.
     * This is used because the concrete Logback version available in the
     * execution environment does not expose a public {@code getBody()} method.
     */
    private static String getBody(BodyEvent be) {
        try {
            Field f = BodyEvent.class.getDeclaredField("body");
            f.setAccessible(true);
            return (String) f.get(be);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access BodyEvent body field", e);
        }
    }

    @Test
    public void testCharacters() throws Exception {
        // --------------------------------------------------------------------
        // 1. Recorder with no prior events – a non‑space character string should
        //    create a new BodyEvent.
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        char[] hello = "hello".toCharArray();
        recorder.characters(hello, 0, hello.length);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("Exactly one event should have been recorded", 1, events.size());
        assertTrue("The recorded event must be a BodyEvent", events.get(0) instanceof BodyEvent);
        BodyEvent be = (BodyEvent) events.get(0);
        assertEquals("BodyEvent should contain the supplied text", "hello", getBody(be));

        // --------------------------------------------------------------------
        // 2. Subsequent characters call – should append to the existing BodyEvent.
        // --------------------------------------------------------------------
        char[] world = "world".toCharArray();
        recorder.characters(world, 0, world.length);

        // Still only one event, but its body should be concatenated.
        events = recorder.getSaxEventList();
        assertEquals("No new event should be added when appending to BodyEvent", 1, events.size());
        be = (BodyEvent) events.get(0);
        assertEquals("BodyEvent should contain concatenated text", "helloworld", getBody(be));

        // --------------------------------------------------------------------
        // 3. Space‑only characters when the previous event *is* a BodyEvent
        //    should be appended (the implementation does not filter them in this case).
        // --------------------------------------------------------------------
        char[] spaces = "   ".toCharArray();
        recorder.characters(spaces, 0, spaces.length);

        events = recorder.getSaxEventList();
        assertEquals("Still a single BodyEvent after space‑only characters", 1, events.size());
        be = (BodyEvent) events.get(0);
        assertEquals("Spaces should be appended to the body", "helloworld   ", getBody(be));

        // --------------------------------------------------------------------
        // 4. Space‑only characters when the previous event is NOT a BodyEvent
        //    should be ignored.
        // --------------------------------------------------------------------
        // Create a fresh recorder to avoid interference from previous BodyEvent.
        recorder = new SaxEventRecorder(context);
        // Simulate a start element – this adds a StartEvent (not a BodyEvent).
        Attributes emptyAttrs = new AttributesImpl();
        recorder.startElement("dummy", null, null, emptyAttrs);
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
