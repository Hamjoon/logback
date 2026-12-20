package ch.qos.logback.core.joran.spi;

// Required imports
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link EventPlayer}.
 *
 * The tests cover:
 * <ul>
 *   <li>Copying the internal event list.</li>
 *   <li>Playing events and delegating to the {@link SaxEventInterpreter}.</li>
 *   <li>Adding events dynamically at a calculated position.</li>
 * </ul>
 *
 * A lightweight concrete subclass of {@link SaxEventInterpreter} (named {@code TestInterpreter})
 * is used to capture the calls made by {@link EventPlayer#play()} without relying on the
 * full Logback runtime.
 */
public class EventPlayerTest {

    /**
     * Simple concrete interpreter that records which methods were invoked and with which
     * event instances.  It extends {@link SaxEventInterpreter} using a constructor that
     * supplies {@code null} for all dependencies – those are not needed for the behaviour
     * under test.
     */
    private static class TestInterpreter extends SaxEventInterpreter {
        final List<StartEvent> startCalls = new ArrayList<>();
        final List<BodyEvent> bodyCalls = new ArrayList<>();
        final List<EndEvent> endCalls = new ArrayList<>();

        public TestInterpreter() {
            // The real SaxEventInterpreter expects (Context, RuleStore, ElementPath, List<SaxEvent>)
            // Passing nulls is acceptable for this test because the overridden methods do not use them.
            super(null, null, null, new ArrayList<SaxEvent>());
        }

        @Override
        public void startElement(StartEvent se) {
            startCalls.add(se);
        }

        @Override
        public void characters(BodyEvent be) {
            bodyCalls.add(be);
        }

        @Override
        public void endElement(EndEvent ee) {
            endCalls.add(ee);
        }
    }

    private TestInterpreter interpreter;
    private List<SaxEvent> initialEvents;
    private EventPlayer player;

    @Before
    public void setUp() {
        interpreter = new TestInterpreter();
        initialEvents = new ArrayList<>();
        player = new EventPlayer(interpreter, initialEvents);
    }

    @Test
    public void getCopyOfPlayerEventList_returnsIndependentCopy() {
        // Prepare a list with two distinct mock events
        StartEvent start = Mockito.mock(StartEvent.class);
        EndEvent end = Mockito.mock(EndEvent.class);
        initialEvents.add(start);
        initialEvents.add(end);

        // Obtain a copy
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // The copy should contain the same elements in the same order
        assertEquals(2, copy.size());
        assertSame(start, copy.get(0));
        assertSame(end, copy.get(1));

        // Modifying the copy must not affect the original list inside EventPlayer
        copy.remove(0);
        assertEquals(2, initialEvents.size()); // original unchanged
        assertEquals(1, copy.size());          // copy changed
    }

    @Test
    public void play_delegatesToInterpreterAccordingToEventType() {
        // Create one mock of each concrete event type
        StartEvent startEvent = Mockito.mock(StartEvent.class);
        BodyEvent bodyEvent = Mockito.mock(BodyEvent.class);
        EndEvent endEvent = Mockito.mock(EndEvent.class);
        // Also add a generic SaxEvent that does not match any specific subclass
        SaxEvent genericEvent = Mockito.mock(SaxEvent.class);

        // Order is important – we expect the interpreter to be called in this exact sequence
        List<SaxEvent> events = Arrays.asList(startEvent, bodyEvent, endEvent, genericEvent);
        EventPlayer p = new EventPlayer(interpreter, events);
        p.play();

        // Verify that each specialized method was invoked exactly once and with the correct instance
        assertEquals(1, interpreter.startCalls.size());
        assertSame(startEvent, interpreter.startCalls.get(0));

        assertEquals(1, interpreter.bodyCalls.size());
        assertSame(bodyEvent, interpreter.bodyCalls.get(0));

        assertEquals(1, interpreter.endCalls.size());
        assertSame(endEvent, interpreter.endCalls.get(0));

        // The generic SaxEvent should not trigger any call
        // (no additional entries beyond the three expected)
        assertEquals(3, interpreter.startCalls.size() + interpreter.bodyCalls.size() + interpreter.endCalls.size());
    }

    @Test
    public void play_ignoresUnsupportedEventTypesWithoutFailing() {
        // Create a mock that is a subclass of SaxEvent but not of StartEvent/BodyEvent/EndEvent
        SaxEvent unknown = Mockito.mock(SaxEvent.class);
        List<SaxEvent> events = Collections.singletonList(unknown);
        EventPlayer p = new EventPlayer(interpreter, events);
        // Should run without throwing an exception
        p.play();

        // No interpreter methods should have been called
        assertTrue(interpreter.startCalls.isEmpty());
        assertTrue(interpreter.bodyCalls.isEmpty());
        assertTrue(interpreter.endCalls.isEmpty());
    }

    @Test
    public void addEventsDynamically_insertsAtCorrectPosition() {
        // Initial list: [A, B]
        StartEvent a = Mockito.mock(StartEvent.class);
        EndEvent b = Mockito.mock(EndEvent.class);
        initialEvents.add(a);
        initialEvents.add(b);

        // Simulate that the player has already processed the first element
        // (currentIndex is package‑private, so we can set it directly)
        player.currentIndex = 1; // points after element A

        // New events to insert: [X, Y]
        BodyEvent x = Mockito.mock(BodyEvent.class);
        StartEvent y = Mockito.mock(StartEvent.class);
        List<SaxEvent> toAdd = Arrays.asList(x, y);

        // Insert with offset = 0 → insertion point = currentIndex + 0 = 1
        player.addEventsDynamically(toAdd, 0);

        // Expected final order: [A, X, Y, B]
        List<SaxEvent> expected = Arrays.asList(a, x, y, b);
        assertEquals(expected, player.saxEvents);
    }

    @Test
    public void addEventsDynamically_withPositiveOffsetInsertsLater() {
        // Initial list: [A, B, C]
        StartEvent a = Mockito.mock(StartEvent.class);
        BodyEvent b = Mockito.mock(BodyEvent.class);
        EndEvent c = Mockito.mock(EndEvent.class);
        initialEvents.addAll(Arrays.asList(a, b, c));

        // Simulate processing up to index 0 (i.e., before the first element)
        player.currentIndex = 0;

        // New events: [X]
        EndEvent x = Mockito.mock(EndEvent.class);
        List<SaxEvent> toAdd = Collections.singletonList(x);

        // offset = 2 → insertion point = 0 + 2 = 2 (after B)
        player.addEventsDynamically(toAdd, 2);

        // Expected order: [A, B, X, C]
        List<SaxEvent> expected = Arrays.asList(a, b, x, c);
        assertEquals(expected, player.saxEvents);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void addEventsDynamically_withNegativeOffsetThrowsException() {
        // Simple list with a single element
        StartEvent a = Mockito.mock(StartEvent.class);
        initialEvents.add(a);

        // Set currentIndex to 0
        player.currentIndex = 0;

        // Attempt to add with a negative offset (illegal for List.addAll)
        List<SaxEvent> toAdd = Collections.singletonList(Mockito.mock(BodyEvent.class));
        player.addEventsDynamically(toAdd, -1);
        // Expect IndexOutOfBoundsException from the underlying List implementation
    }

    @Test
    public void play_withNoEventsDoesNotInteractWithInterpreter() {
        // No events in the list
        EventPlayer emptyPlayer = new EventPlayer(interpreter, new ArrayList<SaxEvent>());
        emptyPlayer.play();

        // Interpreter should have received no callbacks
        assertTrue(interpreter.startCalls.isEmpty());
        assertTrue(interpreter.bodyCalls.isEmpty());
        assertTrue(interpreter.endCalls.isEmpty());
    }
}
