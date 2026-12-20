package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EventPlayerTest {

    /**
     * A simple concrete interpreter that records the events it receives.
     */
    private static class RecordingInterpreter extends SaxEventInterpreter {
        final List<StartEvent> started = new ArrayList<>();
        final List<BodyEvent> bodies = new ArrayList<>();
        final List<EndEvent> ended = new ArrayList<>();

        public RecordingInterpreter() {
            // The super‑constructor accepts many arguments; they are not used by our overridden methods.
            super(null, null, null, null);
        }

        @Override
        public void startElement(StartEvent se) {
            started.add(se);
        }

        @Override
        public void characters(BodyEvent be) {
            bodies.add(be);
        }

        @Override
        public void endElement(EndEvent ee) {
            ended.add(ee);
        }
    }

    /**
     * Helper to create a {@link StartEvent} with the minimum required (all null) arguments.
     */
    private static StartEvent makeStartEvent() {
        // The constructor in logback is:
        // StartEvent(String namespaceURI, String localName, String qName,
        //            Attributes attributes, ElementPath elementPath, Locator locator)
        return new StartEvent(null, null, null, (Attributes) null, null, (Locator) null);
    }

    /**
     * Helper to create a {@link EndEvent} with the minimum required (all null) arguments.
     */
    private static EndEvent makeEndEvent() {
        // The constructor in logback is:
        // EndEvent(String namespaceURI, String localName, String qName, Locator locator)
        return new EndEvent(null, null, null, null);
    }

    /**
     * Helper to create a {@link BodyEvent} with a supplied text.
     */
    private static BodyEvent makeBodyEvent(String text) {
        // The constructor in logback is:
        // BodyEvent(String text, Locator locator)
        return new BodyEvent(text, null);
    }

    @Test
    public void testGetCopyOfPlayerEventList_isIndependentCopy() {
        // Prepare original list
        List<SaxEvent> original = new ArrayList<>();
        original.add(makeStartEvent());
        original.add(makeBodyEvent("hello"));
        original.add(makeEndEvent());

        RecordingInterpreter interpreter = new RecordingInterpreter();
        EventPlayer player = new EventPlayer(interpreter, original);

        // Obtain a copy and verify content equality
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();
        assertEquals("Copy should contain the same number of elements", original.size(), copy.size());
        assertTrue("Copy should be equal to original list", original.containsAll(copy));

        // Modify the copy and ensure original is unchanged
        copy.remove(0);
        assertEquals("Original list size must stay unchanged after modifying the copy",
                3, original.size());
        assertEquals("Copy size reflects removal", 2, copy.size());
    }

    @Test
    public void testPlay_callsInterpreterMethodsInCorrectOrder() {
        // Build a mixed list of events: Start, Body, End, Body, Start, End
        List<SaxEvent> events = new ArrayList<>();
        StartEvent se1 = makeStartEvent();
        BodyEvent be1 = makeBodyEvent("text1");
        EndEvent ee1 = makeEndEvent();
        BodyEvent be2 = makeBodyEvent("text2");
        StartEvent se2 = makeStartEvent();
        EndEvent ee2 = makeEndEvent();

        events.add(se1);
        events.add(be1);
        events.add(ee1);
        events.add(be2);
        events.add(se2);
        events.add(ee2);

        RecordingInterpreter interpreter = new RecordingInterpreter();
        EventPlayer player = new EventPlayer(interpreter, events);

        player.play();

        // Verify that the interpreter received the events in the exact order they appear in the list
        assertEquals("Three start events expected", 2, interpreter.started.size());
        assertSame("First start event should be se1", se1, interpreter.started.get(0));
        assertSame("Second start event should be se2", se2, interpreter.started.get(1));

        assertEquals("Two body events expected", 2, interpreter.bodies.size());
        assertSame("First body event should be be1", be1, interpreter.bodies.get(0));
        assertSame("Second body event should be be2", be2, interpreter.bodies.get(1));

        assertEquals("Two end events expected", 2, interpreter.ended.size());
        assertSame("First end event should be ee1", ee1, interpreter.ended.get(0));
        assertSame("Second end event should be ee2", ee2, interpreter.ended.get(1));
    }

    @Test
    public void testAddEventsDynamically_insertsAtCurrentIndexPlusOffset() throws Exception {
        // Initial list contains three events: A, B, C
        List<SaxEvent> initial = new ArrayList<>();
        StartEvent a = makeStartEvent();
        BodyEvent b = makeBodyEvent("B");
        EndEvent c = makeEndEvent();
        initial.add(a);
        initial.add(b);
        initial.add(c);

        RecordingInterpreter interpreter = new RecordingInterpreter();
        EventPlayer player = new EventPlayer(interpreter, initial);

        // Simulate that the player has already processed the first element (index = 1)
        Field idxField = EventPlayer.class.getDeclaredField("currentIndex");
        idxField.setAccessible(true);
        idxField.setInt(player, 1); // currentIndex now points to element 'b'

        // New events to insert: X, Y
        List<SaxEvent> toInsert = new ArrayList<>();
        StartEvent x = makeStartEvent();
        EndEvent y = makeEndEvent();
        toInsert.add(x);
        toInsert.add(y);

        // Insert with offset 0 => insertion point = currentIndex (1)
        player.addEventsDynamically(toInsert, 0);

        // Expected order after insertion: A, X, Y, B, C
        List<SaxEvent> expected = new ArrayList<>();
        expected.add(a);
        expected.add(x);
        expected.add(y);
        expected.add(b);
        expected.add(c);

        List<SaxEvent> actual = player.getCopyOfPlayerEventList();
        assertEquals("List size after dynamic insertion", expected.size(), actual.size());
        assertArrayEquals("Event order after dynamic insertion",
                expected.toArray(),
                actual.toArray());
    }

    @Test
    public void testAddEventsDynamically_withPositiveOffset() throws Exception {
        // Initial list: 1, 2, 3
        List<SaxEvent> initial = new ArrayList<>();
        StartEvent e1 = makeStartEvent();
        BodyEvent e2 = makeBodyEvent("2");
        EndEvent e3 = makeEndEvent();
        initial.add(e1);
        initial.add(e2);
        initial.add(e3);

        RecordingInterpreter interpreter = new RecordingInterpreter();
        EventPlayer player = new EventPlayer(interpreter, initial);

        // Set currentIndex to 0 (start of list)
        Field idxField = EventPlayer.class.getDeclaredField("currentIndex");
        idxField.setAccessible(true);
        idxField.setInt(player, 0);

        // Events to insert: X
        List<SaxEvent> toInsert = new ArrayList<>();
        BodyEvent x = makeBodyEvent("X");
        toInsert.add(x);

        // Use offset = 2 => insertion point = 0 + 2 = 2 (after the second element)
        player.addEventsDynamically(toInsert, 2);

        // Expected order: 1, 2, X, 3
        List<SaxEvent> expected = new ArrayList<>();
        expected.add(e1);
        expected.add(e2);
        expected.add(x);
        expected.add(e3);

        List<SaxEvent> actual = player.getCopyOfPlayerEventList();
        assertArrayEquals("Insertion with offset 2 should place X after second element",
                expected.toArray(),
                actual.toArray());
    }
}
