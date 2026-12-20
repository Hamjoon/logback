package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventPlayer}.
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>Public API extraction and basic behaviour verification.</li>
 *   <li>Edge‑case handling (empty lists, nulls, out‑of‑range offsets).</li>
 *   <li>Exception scenarios for {@code addEventsDynamically}.</li>
 *   <li>Correct copying semantics of {@code getCopyOfPlayerEventList}.</li>
 * </ul>
 */
public class EventPlayerTest {

    /**
     * Minimal concrete interpreter that records calls made by {@link EventPlayer}.
     * It extends {@link SaxEventInterpreter} because the latter is a concrete
     * class (not an interface/abstract class) and the problem statement forbids
     * mocking only abstract types.
     */
    private static class RecordingInterpreter extends SaxEventInterpreter {
        final List<String> callLog = new ArrayList<>();

        public RecordingInterpreter() {
            // The real constructor requires several arguments; for the purpose
            // of these tests we can safely pass {@code null} because the
            // overridden methods do not depend on them.
            super(null, null, null, Collections.emptyList());
        }

        @Override
        public void startElement(StartEvent se) {
            callLog.add("start");
        }

        @Override
        public void characters(BodyEvent be) {
            callLog.add("body");
        }

        @Override
        public void endElement(EndEvent ee) {
            callLog.add("end");
        }
    }

    /**
     * Helper to create a list containing the three basic event types in the
     * order: Start → Body → End.
     */
    private List<SaxEvent> createSimpleEventSequence() {
        List<SaxEvent> list = new ArrayList<>();
        list.add(new StartEvent());
        list.add(new BodyEvent());
        list.add(new EndEvent());
        return list;
    }

    // -----------------------------------------------------------------------
    // 1. Basic public‑method tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetCopyOfPlayerEventList_ReturnsCopy() {
        List<SaxEvent> original = new ArrayList<>();
        original.add(new StartEvent());

        EventPlayer player = new EventPlayer(new RecordingInterpreter(), original);

        List<SaxEvent> copy = player.getCopyOfPlayerEventList();
        assertNotSame("Returned list must be a new instance", original, copy);
        assertEquals("Copy must contain the same elements", original, copy);

        // Mutate the copy and ensure the original is unchanged
        copy.clear();
        assertEquals("Original list must stay intact after mutating the copy",
                1, original.size());
    }

    @Test
    public void testPlay_ExecutesAllEventsInOrder() {
        List<SaxEvent> events = createSimpleEventSequence();
        RecordingInterpreter interpreter = new RecordingInterpreter();

        EventPlayer player = new EventPlayer(interpreter, events);
        player.play();

        List<String> expected = new ArrayList<>();
        expected.add("start");
        expected.add("body");
        expected.add("end");

        assertEquals("Interpreter should receive calls in the exact order of events",
                expected, interpreter.callLog);
        // After play, currentIndex should be equal to the size of the list
        assertEquals(events.size(), player.currentIndex);
    }

    @Test
    public void testPlay_WithEmptyEventList_DoesNothing() {
        List<SaxEvent> empty = new ArrayList<>();
        RecordingInterpreter interpreter = new RecordingInterpreter();

        EventPlayer player = new EventPlayer(interpreter, empty);
        player.play();

        assertTrue("No interpreter methods should be invoked for an empty list",
                interpreter.callLog.isEmpty());
        assertEquals("currentIndex must remain 0 for empty list", 0, player.currentIndex);
    }

    // -----------------------------------------------------------------------
    // 2. Edge‑case tests for addEventsDynamically
    // -----------------------------------------------------------------------

    @Test
    public void testAddEventsDynamically_InsertsAtCorrectOffset() {
        // Initial list contains a single StartEvent
        List<SaxEvent> initial = new ArrayList<>();
        StartEvent first = new StartEvent();
        initial.add(first);

        RecordingInterpreter interpreter = new RecordingInterpreter();
        EventPlayer player = new EventPlayer(interpreter, initial);

        // Simulate that the player has already processed the first element
        player.currentIndex = 0; // points to the element just processed

        // New events to be inserted after the current index (+1 offset)
        List<SaxEvent> toInsert = new ArrayList<>();
        BodyEvent body = new BodyEvent();
        EndEvent end = new EndEvent();
        toInsert.add(body);
        toInsert.add(end);

        player.addEventsDynamically(toInsert, 1);

        // Expected order: first (already processed), body, end
        List<SaxEvent> expectedOrder = new ArrayList<>();
        expectedOrder.add(first);
        expectedOrder.add(body);
        expectedOrder.add(end);

        assertEquals("The internal event list must reflect the inserted events",
                expectedOrder, player.saxEvents);
    }

    @Test
    public void testAddEventsDynamically_WithZeroOffset_InsertsAtCurrentPosition() {
        List<SaxEvent> initial = new ArrayList<>();
        initial.add(new StartEvent());           // index 0
        initial.add(new EndEvent());             // index 1

        RecordingInterpreter interpreter = new RecordingInterpreter();
        EventPlayer player = new EventPlayer(interpreter, initial);

        // Suppose we are positioned at index 1 (the EndEvent)
        player.currentIndex = 1;

        List<SaxEvent> toInsert = new ArrayList<>();
        BodyEvent body = new BodyEvent();
        toInsert.add(body);

        // offset = 0 → insertion before the element at currentIndex (i.e. before EndEvent)
        player.addEventsDynamically(toInsert, 0);

        List<SaxEvent> expected = new ArrayList<>();
        expected.add(initial.get(0)); // StartEvent
        expected.add(body);           // newly inserted BodyEvent
        expected.add(initial.get(1)); // original EndEvent

        assertEquals("Insertion with offset 0 must place events before currentIndex",
                expected, player.saxEvents);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddEventsDynamically_NegativeOffset_ThrowsException() {
        List<SaxEvent> initial = new ArrayList<>();
        initial.add(new StartEvent());

        RecordingInterpreter interpreter = new RecordingInterpreter();
        EventPlayer player = new EventPlayer(interpreter, initial);
        player.currentIndex = 0;

        List<SaxEvent> toInsert = new ArrayList<>();
        toInsert.add(new BodyEvent());

        // Negative offset should cause IndexOutOfBoundsException from List.addAll
        player.addEventsDynamically(toInsert, -1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddEventsDynamically_OffsetBeyondSize_ThrowsException() {
        List<SaxEvent> initial = new ArrayList<>();
        initial.add(new StartEvent());

        RecordingInterpreter interpreter = new RecordingInterpreter();
        EventPlayer player = new EventPlayer(interpreter, initial);
        player.currentIndex = 0;

        List<SaxEvent> toInsert = new ArrayList<>();
        toInsert.add(new BodyEvent());

        // Offset larger than the remaining slots → exception
        player.addEventsDynamically(toInsert, 10);
    }

    @Test
    public void testAddEventsDynamically_InsertingEmptyListDoesNotChangeOrder() {
        List<SaxEvent> initial = new ArrayList<>();
        StartEvent start = new StartEvent();
        EndEvent end = new EndEvent();
        initial.add(start);
        initial.add(end);

        RecordingInterpreter interpreter = new RecordingInterpreter();
        EventPlayer player = new EventPlayer(interpreter, initial);
        player.currentIndex = 0;

        // Insert an empty list at a valid offset
        player.addEventsDynamically(Collections.emptyList(), 1);

        List<SaxEvent> expected = new ArrayList<>();
        expected.add(start);
        expected.add(end);

        assertEquals("Inserting an empty list must leave the original list untouched",
                expected, player.saxEvents);
    }

    // -----------------------------------------------------------------------
    // 3. Additional sanity checks (optional but useful)
    // -----------------------------------------------------------------------

    @Test
    public void testPlay_AfterDynamicInsertionProcessesNewEvents() {
        // Build initial list with a single StartEvent
        List<SaxEvent> initial = new ArrayList<>();
        StartEvent start = new StartEvent();
        initial.add(start);

        RecordingInterpreter interpreter = new RecordingInterpreter();
        EventPlayer player = new EventPlayer(interpreter, initial);

        // Play first event
        player.play(); // this will process the StartEvent

        // Reset interpreter log for clarity
        interpreter.callLog.clear();

        // Simulate that we are now at the end of the list
        player.currentIndex = initial.size();

        // Dynamically add Body + End events after the current position (offset 0)
        List<SaxEvent> toInsert = new ArrayList<>();
        BodyEvent body = new BodyEvent();
        EndEvent end = new EndEvent();
        toInsert.add(body);
        toInsert.add(end);
        player.addEventsDynamically(toInsert, 0);

        // Play again – it should now process the newly added events
        player.play();

        List<String> expected = new ArrayList<>();
        expected.add("body");
        expected.add("end");

        assertEquals("After dynamic insertion, play() must handle the newly added events",
                expected, interpreter.callLog);
    }
}
