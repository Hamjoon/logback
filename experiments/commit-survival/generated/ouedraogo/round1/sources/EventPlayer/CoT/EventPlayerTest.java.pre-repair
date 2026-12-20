package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class EventPlayerTest {

    /*** ----------------------------------------------------------------------
     *  Public methods of EventPlayer (extracted)
     * ---------------------------------------------------------------------- */
    // public List<SaxEvent> getCopyOfPlayerEventList()
    // public void play()
    // public void addEventsDynamically(List<SaxEvent> eventList, int offset)

    private SaxEventInterpreter interpreterMock;
    private List<SaxEvent> initialEvents;
    private EventPlayer eventPlayer;

    @Before
    public void setUp() {
        // Create a mock interpreter – we only need to verify that the correct
        // callbacks are invoked.
        interpreterMock = mock(SaxEventInterpreter.class);

        // Initialise an empty list; individual tests will populate it as needed.
        initialEvents = new ArrayList<>();
        eventPlayer = new EventPlayer(interpreterMock, initialEvents);
    }

    /*** ----------------------------------------------------------------------
     *  Basic test for getCopyOfPlayerEventList()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetCopyOfPlayerEventListReturnsIndependentList() {
        // Arrange – add two mock events to the original list.
        StartEvent startEvent = mock(StartEvent.class);
        EndEvent endEvent = mock(EndEvent.class);
        initialEvents.add(startEvent);
        initialEvents.add(endEvent);

        // Act
        List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();

        // Assert – the copy contains the same elements but is a different object.
        assertThat(copy, is(not(sameInstance(initialEvents))));
        assertEquals(2, copy.size());
        assertThat(copy, contains(startEvent, endEvent));

        // Mutate the original list and ensure the copy does not change.
        initialEvents.clear();
        assertEquals(2, copy.size());
    }

    /*** ----------------------------------------------------------------------
     *  Basic test for play() – normal flow with one of each event type
     * ---------------------------------------------------------------------- */
    @Test
    public void testPlayInvokesInterpreterMethodsInCorrectOrder() {
        // Arrange – create one event of each concrete type.
        StartEvent start = mock(StartEvent.class);
        BodyEvent body = mock(BodyEvent.class);
        EndEvent end = mock(EndEvent.class);

        // Add them to the player in the order they should be processed.
        initialEvents.add(start);
        initialEvents.add(body);
        initialEvents.add(end);

        // Act
        eventPlayer.play();

        // Assert – verify each interpreter method was called exactly once
        // and in the expected order.
        InOrder inOrder = inOrder(interpreterMock);
        inOrder.verify(interpreterMock).startElement(start);
        inOrder.verify(interpreterMock).characters(body);
        inOrder.verify(interpreterMock).endElement(end);
        inOrder.verifyNoMoreInteractions();
    }

    /*** ----------------------------------------------------------------------
     *  Edge case: play() with an empty event list – interpreter must not be called
     * ---------------------------------------------------------------------- */
    @Test
    public void testPlayWithEmptyListDoesNothing() {
        // No events added to initialEvents (it is empty).

        // Act
        eventPlayer.play();

        // Assert – interpreter should have zero interactions.
        verifyZeroInteractions(interpreterMock);
    }

    /*** ----------------------------------------------------------------------
     *  Edge case: play() with an unknown SaxEvent subclass – should be ignored
     * ---------------------------------------------------------------------- */
    @Test
    public void testPlayIgnoresUnknownSaxEventSubtypes() {
        // Arrange – a plain SaxEvent (cannot be cast to any known subclass)
        SaxEvent unknown = mock(SaxEvent.class);
        initialEvents.add(unknown);

        // Act
        eventPlayer.play();

        // Assert – no interpreter method should be invoked.
        verifyZeroInteractions(interpreterMock);
    }

    /*** ----------------------------------------------------------------------
     *  Basic test for addEventsDynamically – insertion at currentIndex + offset
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddEventsDynamicallyInsertsAtCorrectPosition() {
        // Arrange – pre‑populate player with three events.
        StartEvent ev1 = mock(StartEvent.class);
        BodyEvent ev2 = mock(BodyEvent.class);
        EndEvent ev3 = mock(EndEvent.class);
        initialEvents.add(ev1);
        initialEvents.add(ev2);
        initialEvents.add(ev3);

        // Simulate that play() has already processed the first two events.
        // The loop sets currentIndex to the index of the next element to be processed.
        // We set it manually because the test is not invoking play().
        eventPlayer.currentIndex = 2; // points to ev3 (index 2)

        // Events to be inserted dynamically.
        StartEvent newStart = mock(StartEvent.class);
        BodyEvent newBody = mock(BodyEvent.class);
        List<SaxEvent> toInsert = new ArrayList<>();
        toInsert.add(newStart);
        toInsert.add(newBody);

        // Act – offset 0 means insertion right after currentIndex (i.e., before ev3).
        eventPlayer.addEventsDynamically(toInsert, 0);

        // Expected order: ev1, ev2, newStart, newBody, ev3
        List<SaxEvent> expected = new ArrayList<>();
        Collections.addAll(expected, ev1, ev2, newStart, newBody, ev3);

        assertEquals(expected, initialEvents);
    }

    /*** ----------------------------------------------------------------------
     *  Edge case: addEventsDynamically with negative offset – should throw
     * ---------------------------------------------------------------------- */
    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddEventsDynamicallyWithNegativeOffsetThrows() {
        // Arrange – list has one element, currentIndex = 0
        StartEvent ev = mock(StartEvent.class);
        initialEvents.add(ev);
        eventPlayer.currentIndex = 0;

        // Act – offset -1 leads to index -1, which is illegal.
        eventPlayer.addEventsDynamically(Collections.singletonList(mock(BodyEvent.class)), -1);
    }

    /*** ----------------------------------------------------------------------
     *  Edge case: addEventsDynamically with offset beyond list size – throws
     * ---------------------------------------------------------------------- */
    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddEventsDynamicallyWithTooLargeOffsetThrows() {
        // Arrange – list has two elements, currentIndex = 1
        initialEvents.add(mock(StartEvent.class));
        initialEvents.add(mock(EndEvent.class));
        eventPlayer.currentIndex = 1;

        // Offset 5 would try to insert at index 6, which exceeds size (2)
        eventPlayer.addEventsDynamically(Collections.singletonList(mock(BodyEvent.class)), 5);
    }

    /*** ----------------------------------------------------------------------
     *  Additional sanity test: after addEventsDynamically, play() processes new events
     * ---------------------------------------------------------------------- */
    @Test
    public void testPlayProcessesDynamicallyAddedEvents() {
        // Arrange – initial list empty, currentIndex = 0
        eventPlayer.currentIndex = 0;

        // Dynamically add a StartEvent and an EndEvent at offset 0.
        StartEvent dynStart = mock(StartEvent.class);
        EndEvent dynEnd = mock(EndEvent.class);
        List<SaxEvent> dynList = new ArrayList<>();
        dynList.add(dynStart);
        dynList.add(dynEnd);
        eventPlayer.addEventsDynamically(dynList, 0);

        // Act
        eventPlayer.play();

        // Assert – both interpreter callbacks should have been invoked.
        verify(interpreterMock).startElement(dynStart);
        verify(interpreterMock).endElement(dynEnd);
        verifyNoMoreInteractions(interpreterMock);
    }
}
