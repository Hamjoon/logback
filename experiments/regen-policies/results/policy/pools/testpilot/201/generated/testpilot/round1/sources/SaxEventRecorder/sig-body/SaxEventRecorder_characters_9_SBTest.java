package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link SaxEventRecorder#characters(char[], int, int)}.
 */
public class SaxEventRecorder_characters_9_SBTest {

    @Test
    public void testCharacters() {
        // -------------------------------------------------
        // 1. Normal text creates a BodyEvent
        // -------------------------------------------------
        ContextAware ca = Mockito.mock(ContextAware.class);
        SaxEventRecorder recorder = new SaxEventRecorder(ca);

        String first = "hello";
        recorder.characters(first.toCharArray(), 0, first.length());

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("Exactly one event after first characters()", 1, events.size());
        assertTrue("Event should be a BodyEvent", events.get(0) instanceof BodyEvent);
        BodyEvent be = (BodyEvent) events.get(0);
        assertEquals("BodyEvent should contain the supplied text", first, be.getBody());

        // -------------------------------------------------
        // 2. Subsequent characters are appended to the same BodyEvent
        // -------------------------------------------------
        String second = " world";
        recorder.characters(second.toCharArray(), 0, second.length());

        events = recorder.getSaxEventList();
        assertEquals("Still only one event after appending characters()", 1, events.size());
        be = (BodyEvent) events.get(0);
        assertEquals("BodyEvent should contain concatenated text", first + second, be.getBody());

        // -------------------------------------------------
        // 3. Space‑only text is ignored when there is no preceding BodyEvent
        // -------------------------------------------------
        SaxEventRecorder recorder2 = new SaxEventRecorder(ca);
        String spaces = "   ";
        recorder2.characters(spaces.toCharArray(), 0, spaces.length());

        List<SaxEvent> events2 = recorder2.getSaxEventList();
        assertTrue("Space‑only text should not create a BodyEvent", events2.isEmpty());
    }
}
