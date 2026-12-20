package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link SaxEventRecorder#characters(char[], int, int)}.
 */
public class SaxEventRecorder_characters_9_SBTest {

    /**
     * Helper that extracts the body text from a {@link BodyEvent} using reflection.
     * This works regardless of the visibility of the underlying field or accessor
     * method in the version of Logback that is on the class‑path.
     */
    private static String getBodyText(BodyEvent be) {
        try {
            // First try a public getter (newer Logback versions)
            try {
                return (String) be.getClass().getMethod("getBody").invoke(be);
            } catch (NoSuchMethodException ignored) {
                // fall‑through to field access
            }
            // Fallback to direct field access (older Logback versions)
            Field f = be.getClass().getDeclaredField("body");
            f.setAccessible(true);
            return (String) f.get(be);
        } catch (Exception e) {
            throw new AssertionError("Unable to retrieve body text from BodyEvent", e);
        }
    }

    @Test
    public void testCharacters() {
        // -------------------------------------------------
        // 1. Normal text creates a BodyEvent
        // -------------------------------------------------
        Context ctx = new ContextBase();                 // SaxEventRecorder expects a Context
        SaxEventRecorder recorder = new SaxEventRecorder(ctx);

        String first = "hello";
        recorder.characters(first.toCharArray(), 0, first.length());

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("Exactly one event after first characters()", 1, events.size());
        assertTrue("Event should be a BodyEvent", events.get(0) instanceof BodyEvent);
        BodyEvent be = (BodyEvent) events.get(0);
        assertEquals("BodyEvent should contain the supplied text", first, getBodyText(be));

        // -------------------------------------------------
        // 2. Subsequent characters are appended to the same BodyEvent
        // -------------------------------------------------
        String second = " world";
        recorder.characters(second.toCharArray(), 0, second.length());

        events = recorder.getSaxEventList();
        assertEquals("Still only one event after appending characters()", 1, events.size());
        be = (BodyEvent) events.get(0);
        assertEquals("BodyEvent should contain concatenated text", first + second, getBodyText(be));

        // -------------------------------------------------
        // 3. Space‑only text is ignored when there is no preceding BodyEvent
        // -------------------------------------------------
        SaxEventRecorder recorder2 = new SaxEventRecorder(ctx);
        String spaces = "   ";
        recorder2.characters(spaces.toCharArray(), 0, spaces.length());

        List<SaxEvent> events2 = recorder2.getSaxEventList();
        assertTrue("Space‑only text should not create a BodyEvent", events2.isEmpty());
    }
}
