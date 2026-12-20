package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.junit.Before;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class EventPlayerTest {

    private SaxEventInterpreter interpreterMock;
    private List<SaxEvent> initialEvents;

    @Before
    public void setUp() {
        // Create a mock interpreter – it is a concrete class, so Mockito can mock it safely.
        interpreterMock = mock(SaxEventInterpreter.class);

        // Prepare a simple list of mocked events for the generic tests.
        initialEvents = new ArrayList<>();
        initialEvents.add(mock(StartEvent.class));
        initialEvents.add(mock(BodyEvent.class));
        initialEvents.add(mock(EndEvent.class));
    }

    /**
     * Verify that {@code getCopyOfPlayerEventList()} returns a shallow copy that is
     * independent from the internal list held by EventPlayer.
     */
    @Test
    public void testGetCopyOfPlayerEventListReturnsIndependentCopy() {
        EventPlayer player = new EventPlayer(interpreterMock, initialEvents);

        // Obtain a copy and mutate the original list.
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();
        assertThat(copy, hasSize(initialEvents.size()));
        assertThat(copy, is(not(sameInstance(initialEvents))));

        // Change the original list – the copy must stay unchanged.
        initialEvents.clear();
        assertThat(copy, hasSize(3));
        // Also verify that further modifications to the copy do not affect the player.
        copy.remove(0);
        assertThat(player.getCopyOfPlayerEventList(), hasSize(3));
    }

    /**
     * Verify that {@code play()} walks through the event list and calls the appropriate
     * methods on the interpreter for each concrete event type, preserving order.
     */
    @Test
    public void testPlayInvokesInterpreterMethodsInCorrectOrder() {
        // Create distinct mock events for each type.
        StartEvent startEvent = mock(StartEvent.class);
        BodyEvent bodyEvent = mock(BodyEvent.class);
        EndEvent endEvent = mock(EndEvent.class);

        List<SaxEvent> events = new ArrayList<>();
        events.add(startEvent);
        events.add(bodyEvent);
        events.add(endEvent);

        EventPlayer player = new EventPlayer(interpreterMock, events);
        player.play();

        // Verify that the interpreter received exactly one call for each event type,
        // and that the calls occurred in the same order as the events in the list.
        InOrder inOrder = inOrder(interpreterMock);
        inOrder.verify(interpreterMock).startElement(startEvent);
        inOrder.verify(interpreterMock).characters(bodyEvent);
        inOrder.verify(interpreterMock).endElement(endEvent);
        // No other interactions should have happened.
        verifyNoMoreInteractions(interpreterMock);
    }

    /**
     * Verify that {@code addEventsDynamically()} inserts a list of events at the position
     * defined by {@code currentIndex + offset}.
     */
    @Test
    public void testAddEventsDynamicallyInsertsAtCorrectPosition() throws Exception {
        // Base list: [A, B, C]
        StartEvent eventA = mock(StartEvent.class);
        BodyEvent eventB = mock(BodyEvent.class);
        EndEvent eventC = mock(EndEvent.class);
        List<SaxEvent> baseList = new ArrayList<>();
        baseList.add(eventA);
        baseList.add(eventB);
        baseList.add(eventC);

        EventPlayer player = new EventPlayer(interpreterMock, baseList);

        // Simulate that the player has already processed the first two events.
        // This is done by setting the private field 'currentIndex' via reflection.
        Field currentIndexField = EventPlayer.class.getDeclaredField("currentIndex");
        currentIndexField.setAccessible(true);
        currentIndexField.setInt(player, 2); // points after eventB (index 2)

        // Prepare events to be added dynamically: [X, Y]
        StartEvent eventX = mock(StartEvent.class);
        EndEvent eventY = mock(EndEvent.class);
        List<SaxEvent> toAdd = new ArrayList<>();
        toAdd.add(eventX);
        toAdd.add(eventY);

        // Insert with offset = 0 → insertion point = currentIndex (2)
        player.addEventsDynamically(toAdd, 0);

        // Expected order after insertion: [A, B, X, Y, C]
        List<SaxEvent> expected = new ArrayList<>();
        expected.add(eventA);
        expected.add(eventB);
        expected.add(eventX);
        expected.add(eventY);
        expected.add(eventC);

        assertThat(player.getCopyOfPlayerEventList(), contains(expected.toArray()));
    }

    /**
     * Ensure that calling {@code addEventsDynamically()} with a negative offset correctly
     * inserts before the current index.
     */
    @Test
    public void testAddEventsDynamicallyWithNegativeOffset() throws Exception {
        // Base list: [1, 2, 3]
        StartEvent ev1 = mock(StartEvent.class);
        BodyEvent ev2 = mock(BodyEvent.class);
        EndEvent ev3 = mock(EndEvent.class);
        List<SaxEvent> base = new ArrayList<>();
        base.add(ev1);
        base.add(ev2);
        base.add(ev3);

        EventPlayer player = new EventPlayer(interpreterMock, base);

        // Simulate that the player is positioned after the first element (index = 1)
        Field idxField = EventPlayer.class.getDeclaredField("currentIndex");
        idxField.setAccessible(true);
        idxField.setInt(player, 1);

        // Events to add: [X]
        StartEvent evX = mock(StartEvent.class);
        List<SaxEvent> add = new ArrayList<>();
        add.add(evX);

        // offset = -1 → insertion point = 0 (before the element at index 1)
        player.addEventsDynamically(add, -1);

        // Expected order: [X, 1, 2, 3]
        List<SaxEvent> expected = new ArrayList<>();
        expected.add(evX);
        expected.add(ev1);
        expected.add(ev2);
        expected.add(ev3);

        assertThat(player.getCopyOfPlayerEventList(), contains(expected.toArray()));
    }

    /**
     * Verify that {@code play()} gracefully handles an empty event list (no exceptions,
     * no interpreter interaction).
     */
    @Test
    public void testPlayWithEmptyEventListDoesNothing() {
        EventPlayer player = new EventPlayer(interpreterMock, new ArrayList<SaxEvent>());
        player.play();

        // No interaction with the interpreter should have occurred.
        verifyZeroInteractions(interpreterMock);
    }
}
