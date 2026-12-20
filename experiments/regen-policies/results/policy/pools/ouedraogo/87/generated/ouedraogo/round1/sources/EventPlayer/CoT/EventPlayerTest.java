package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link EventPlayer}.
 *
 * The public API of {@link EventPlayer} is:
 * <ul>
 *   <li> {@code public List<SaxEvent> getCopyOfPlayerEventList()}</li>
 *   <li> {@code public void play()}</li>
 *   <li> {@code public void addEventsDynamically(List<SaxEvent> eventList, int offset)}</li>
 * </ul>
 *
 * The tests cover:
 * <ol>
 *   <li>basic happy‑path behaviour of each method,</li>
 *   <li>edge cases such as empty event lists, null arguments, and illegal offsets,</li>
 *   <li>verification that {@code play()} forwards the events to the supplied {@link SaxEventInterpreter} in the correct order.</li>
 * </ol>
 */
public class EventPlayerTest {

    /** -----------------------------------------------------------------------
     *  Helper class that records calls made by EventPlayer.
     *  --------------------------------------------------------------------- */
    private static class RecordingInterpreter extends SaxEventInterpreter {
        final List<String> calls = new ArrayList<>();

        public RecordingInterpreter() {
            // The real SaxEventInterpreter constructor needs a Context, RuleStore,
            // ElementPath and a List<SaxEvent>.  All of those classes have public
            // no‑arg constructors in the Logback test harness, so we can safely use them.
            super(new Context(), new RuleStore(), new ElementPath(), new ArrayList<SaxEvent>());
        }

        @Override
        public void startElement(StartEvent se) {
            calls.add("start:" + se.getLocalName());
        }

        @Override
        public void characters(BodyEvent be) {
            calls.add("body:" + be.getText());
        }

        @Override
        public void endElement(EndEvent ee) {
            calls.add("end:" + ee.getLocalName());
        }
    }

    /** -----------------------------------------------------------------------
     *  1. List public methods (extracted from the source)
     *  --------------------------------------------------------------------- */
    // public List<SaxEvent> getCopyOfPlayerEventList()
    // public void play()
    // public void addEventsDynamically(List<SaxEvent> eventList, int offset)

    /** -----------------------------------------------------------------------
     *  2. Basic happy‑path tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testGetCopyOfPlayerEventList_returnsIndependentList() {
        // arrange
        List<SaxEvent> original = new ArrayList<>();
        original.add(new StartEvent());   // assume default ctor works
        original.add(new BodyEvent());
        original.add(new EndEvent());

        EventPlayer player = new EventPlayer(new RecordingInterpreter(), original);

        // act
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // assert – copy has same size and elements
        assertEquals(original.size(), copy.size());
        assertTrue(copy.containsAll(original));

        // modify the copy and ensure original is untouched
        copy.clear();
        assertEquals(0, copy.size());
        assertEquals(3, original.size());
    }

    @Test
    public void testPlay_forwardsEventsInCorrectOrder() {
        // arrange
        RecordingInterpreter interpreter = new RecordingInterpreter();

        List<SaxEvent> events = new ArrayList<>();
        StartEvent start = new StartEvent(); // default ctor
        BodyEvent body = new BodyEvent();    // default ctor
        EndEvent end = new EndEvent();       // default ctor

        // Populate dummy data that our RecordingInterpreter can read
        // (the real classes expose getters; we simply rely on default values)
        events.add(start);
        events.add(body);
        events.add(end);

        EventPlayer player = new EventPlayer(interpreter, events);

        // act
        player.play();

        // assert – interpreter received calls in the same order
        List<String> expected = new ArrayList<>();
        expected.add("start:" + start.getLocalName());
        expected.add("body:" + body.getText());
        expected.add("end:" + end.getLocalName());

        assertEquals(expected, interpreter.calls);
    }

    @Test
    public void testAddEventsDynamically_insertsAtCorrectPosition() {
        // arrange
        RecordingInterpreter interpreter = new RecordingInterpreter();

        List<SaxEvent> base = new ArrayList<>();
        base.add(new StartEvent());   // index 0
        base.add(new EndEvent());     // index 1

        EventPlayer player = new EventPlayer(interpreter, base);

        // we will insert a BodyEvent after the first element (offset = 1)
        List<SaxEvent> toInsert = new ArrayList<>();
        BodyEvent body = new BodyEvent();
        toInsert.add(body);

        // act – currentIndex is initially 0, we set it manually to emulate a
        // situation where play() has already processed the first element.
        player.currentIndex = 0;
        player.addEventsDynamically(toInsert, 1);

        // assert – the list now contains start, body, end in that order
        List<SaxEvent> expectedOrder = new ArrayList<>();
        expectedOrder.add(base.get(0)); // StartEvent
        expectedOrder.add(body);
        expectedOrder.add(base.get(1)); // EndEvent

        assertEquals(expectedOrder, player.saxEvents);
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case and exception tests
     *  --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_nullEventList_throwsNPE() {
        // The constructor does not guard against a null list; a NPE is expected
        new EventPlayer(new RecordingInterpreter(), null);
    }

    @Test
    public void testPlay_withEmptyEventList_doesNothing() {
        // arrange
        RecordingInterpreter interpreter = new RecordingInterpreter();
        List<SaxEvent> empty = new ArrayList<>();

        EventPlayer player = new EventPlayer(interpreter, empty);

        // act
        player.play();

        // assert – no calls were recorded
        assertTrue(interpreter.calls.isEmpty());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddEventsDynamically_negativeOffset_throwsException() {
        // arrange
        RecordingInterpreter interpreter = new RecordingInterpreter();
        List<SaxEvent> base = new ArrayList<>();
        base.add(new StartEvent());

        EventPlayer player = new EventPlayer(interpreter, base);
        player.currentIndex = 0; // simulate that we are at the first element

        List<SaxEvent> toInsert = new ArrayList<>();
        toInsert.add(new BodyEvent());

        // act – negative offset leads to a negative insertion index
        player.addEventsDynamically(toInsert, -5);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddEventsDynamically_offsetBeyondSize_throwsException() {
        // arrange
        RecordingInterpreter interpreter = new RecordingInterpreter();
        List<SaxEvent> base = new ArrayList<>();
        base.add(new StartEvent());

        EventPlayer player = new EventPlayer(interpreter, base);
        player.currentIndex = 0; // after first element

        List<SaxEvent> toInsert = new ArrayList<>();
        toInsert.add(new BodyEvent());

        // act – offset that pushes the insertion point past the list size
        player.addEventsDynamically(toInsert, 10);
    }

    /** -----------------------------------------------------------------------
     *  4. Additional sanity checks
     *  --------------------------------------------------------------------- */

    @Test
    public void testGetCopyOfPlayerEventList_modifyingOriginalDoesNotAffectCopy() {
        // arrange
        List<SaxEvent> original = new ArrayList<>();
        original.add(new StartEvent());

        EventPlayer player = new EventPlayer(new RecordingInterpreter(), original);

        // act
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();
        original.clear(); // modify original after copy was taken

        // assert
        assertEquals(1, copy.size()); // copy still has the element
        assertEquals(0, original.size()); // original is now empty
    }
}
