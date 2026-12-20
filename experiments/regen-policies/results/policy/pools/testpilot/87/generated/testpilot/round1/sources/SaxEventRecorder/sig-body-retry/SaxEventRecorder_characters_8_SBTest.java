package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_characters_8_SBTest {

    @Test
    public void testCharacters() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a non‑space character sequence creates a BodyEvent
        // -----------------------------------------------------------------
        SaxEventRecorder recorder = new SaxEventRecorder(
                new ContextAwareImpl(new ContextBase(), new Object()));
        char[] hello = "hello".toCharArray();
        recorder.characters(hello, 0, hello.length);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("Exactly one event should be recorded", 1, events.size());
        assertTrue("The event must be a BodyEvent", events.get(0) instanceof BodyEvent);
        assertEquals("Body content must match the supplied characters", "hello", getBody((BodyEvent) events.get(0)));

        // -----------------------------------------------------------------
        // 2. Verify that subsequent characters are appended to the same BodyEvent
        // -----------------------------------------------------------------
        char[] world = "world".toCharArray();
        recorder.characters(world, 0, world.length);

        // Still only one event, but its body should be concatenated
        assertEquals("Still only one event after appending", 1, events.size());
        assertEquals("Body should be concatenated", "helloworld", getBody((BodyEvent) events.get(0)));

        // -----------------------------------------------------------------
        // 3. Verify that a space‑only character sequence is ignored when the
        //    previous event is NOT a BodyEvent
        // -----------------------------------------------------------------
        SaxEventRecorder recorder2 = new SaxEventRecorder(
                new ContextAwareImpl(new ContextBase(), new Object()));
        char[] spaces = "   ".toCharArray(); // three spaces
        recorder2.characters(spaces, 0, spaces.length);

        List<SaxEvent> events2 = recorder2.getSaxEventList();
        assertTrue("No events should be recorded for space‑only text", events2.isEmpty());
    }

    /**
     * Helper that extracts the private {@code body} field from a {@link BodyEvent}.
     * The field is package‑private in Logback, but using reflection makes the test
     * robust against visibility changes.
     */
    private static String getBody(BodyEvent be) throws Exception {
        Field bodyField = BodyEvent.class.getDeclaredField("body");
        bodyField.setAccessible(true);
        return (String) bodyField.get(be);
    }
}
