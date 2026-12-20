package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EventPlayer_play_Test {

    @Mock
    private SaxEventInterpreter interpreterMock;

    private List<SaxEvent> eventList;

    private EventPlayer eventPlayer;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mutable list that will hold the events for each test
        eventList = new ArrayList<>();
        // Create the EventPlayer instance with the mocked interpreter and the fresh list
        eventPlayer = new EventPlayer(interpreterMock, eventList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination
        reset(interpreterMock);
    }

    private static Stream<Arguments> singleEventProvider() {
        return Stream.of(Arguments.of(StartEvent.class), Arguments.of(BodyEvent.class), Arguments.of(EndEvent.class));
    }

    private static Stream<Arguments> multipleSameTypeProvider() {
        return Stream.of(// [StartEvent, StartEvent, EndEvent] will be handled in separate test
        Arguments.of(StartEvent.class, 2), // three BodyEvents
        Arguments.of(BodyEvent.class, 3));
    }

    @Test
    void play_callsInterpreterMethodsAccordingToEventTypes() {
        // GIVEN – a sequence containing one of each event type
        StartEvent startEvent = mock(StartEvent.class);
        BodyEvent bodyEvent = mock(BodyEvent.class);
        EndEvent endEvent = mock(EndEvent.class);
        eventList.add(startEvent);
        eventList.add(bodyEvent);
        eventList.add(endEvent);
        // WHEN – the player processes the list
        eventPlayer.play();
        // THEN – the interpreter receives the corresponding calls in order
        InOrder inOrder = inOrder(interpreterMock);
        inOrder.verify(interpreterMock).startElement(startEvent);
        inOrder.verify(interpreterMock).characters(bodyEvent);
        inOrder.verify(interpreterMock).endElement(endEvent);
        // No further interactions
        verifyNoMoreInteractions(interpreterMock);
        assertEquals(3, eventPlayer.currentIndex);
    }

    @Test
    void play_withEmptyEventList_performsNoInterpreterCalls() {
        // GIVEN – an empty event list (already set up in @BeforeEach)
        // WHEN
        eventPlayer.play();
        // THEN – interpreter should never be invoked
        verifyNoInteractions(interpreterMock);
        assertEquals(0, eventPlayer.currentIndex);
    }

    @Test
    void play_ignoresUnknownEventTypes() {
        // GIVEN – an event that is not StartEvent, BodyEvent or EndEvent
        SaxEvent unknownEvent = mock(SaxEvent.class);
        eventList.add(unknownEvent);
        // WHEN
        eventPlayer.play();
        // THEN – interpreter should not be called at all
        verifyNoInteractions(interpreterMock);
        assertEquals(1, eventPlayer.currentIndex);
    }

    /* --------------------------------------------------------------
     * Group: Single Event Types (parameterized)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "Single event type: {0}")
    @MethodSource("singleEventProvider")
    void play_singleEventTypes(Class<? extends SaxEvent> eventClass) {
        // GIVEN – a list that contains exactly one event of the supplied type
        SaxEvent event = mock(eventClass);
        eventList.add(event);
        // WHEN
        eventPlayer.play();
        // THEN – only the matching interpreter method is invoked once
        if (event instanceof StartEvent) {
            verify(interpreterMock).startElement((StartEvent) event);
        } else if (event instanceof BodyEvent) {
            verify(interpreterMock).characters((BodyEvent) event);
        } else if (event instanceof EndEvent) {
            verify(interpreterMock).endElement((EndEvent) event);
        } else {
            fail("Unsupported event class supplied to the test");
        }
        verifyNoMoreInteractions(interpreterMock);
        assertEquals(1, eventPlayer.currentIndex);
    }

    /* --------------------------------------------------------------
     * Group: Mixed Event Types
     * -------------------------------------------------------------- */
    @Test
    void play_mixedEventTypes_naturalOrder() {
        // GIVEN – Start, Body, End in natural order
        StartEvent start = mock(StartEvent.class);
        BodyEvent body = mock(BodyEvent.class);
        EndEvent end = mock(EndEvent.class);
        eventList.add(start);
        eventList.add(body);
        eventList.add(end);
        // WHEN
        eventPlayer.play();
        // THEN – calls occur in the same order and currentIndex ends at 3
        InOrder inOrder = inOrder(interpreterMock);
        inOrder.verify(interpreterMock).startElement(start);
        inOrder.verify(interpreterMock).characters(body);
        inOrder.verify(interpreterMock).endElement(end);
        verifyNoMoreInteractions(interpreterMock);
        assertEquals(3, eventPlayer.currentIndex);
    }

    @Test
    void play_mixedEventTypes_unordered() {
        // GIVEN – Start, End, Body (order broken)
        StartEvent start = mock(StartEvent.class);
        EndEvent end = mock(EndEvent.class);
        BodyEvent body = mock(BodyEvent.class);
        eventList.add(start);
        eventList.add(end);
        eventList.add(body);
        // WHEN
        eventPlayer.play();
        // THEN – interpreter methods follow the actual sequence
        InOrder inOrder = inOrder(interpreterMock);
        inOrder.verify(interpreterMock).startElement(start);
        inOrder.verify(interpreterMock).endElement(end);
        inOrder.verify(interpreterMock).characters(body);
        verifyNoMoreInteractions(interpreterMock);
        assertEquals(3, eventPlayer.currentIndex);
    }

    /* --------------------------------------------------------------
     * Group: Multiple Same Type Events (parameterized)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "Multiple same‑type events: {0} repeated {1} times")
    @MethodSource("multipleSameTypeProvider")
    void play_multipleSameTypeEvents(Class<? extends SaxEvent> eventClass, int repeatCount) {
        // GIVEN – a list containing `repeatCount` events of the same type
        List<SaxEvent> mocks = new ArrayList<>();
        for (int i = 0; i < repeatCount; i++) {
            SaxEvent ev = mock(eventClass);
            mocks.add(ev);
            eventList.add(ev);
        }
        // WHEN
        eventPlayer.play();
        // THEN – the corresponding interpreter method is called exactly `repeatCount` times
        if (eventClass == StartEvent.class) {
            for (SaxEvent ev : mocks) {
                verify(interpreterMock).startElement((StartEvent) ev);
            }
            verify(interpreterMock, never()).characters(any());
            verify(interpreterMock, never()).endElement(any());
        } else if (eventClass == BodyEvent.class) {
            for (SaxEvent ev : mocks) {
                verify(interpreterMock).characters((BodyEvent) ev);
            }
            verify(interpreterMock, never()).startElement(any());
            verify(interpreterMock, never()).endElement(any());
        } else if (eventClass == EndEvent.class) {
            for (SaxEvent ev : mocks) {
                verify(interpreterMock).endElement((EndEvent) ev);
            }
            verify(interpreterMock, never()).startElement(any());
            verify(interpreterMock, never()).characters(any());
        } else {
            fail("Unsupported event class for this test");
        }
        verifyNoMoreInteractions(interpreterMock);
        assertEquals(repeatCount, eventPlayer.currentIndex);
    }

    @Test
    void play_multipleSameTypeEvents_startStartEnd() {
        // GIVEN – [StartEvent, StartEvent, EndEvent]
        StartEvent start1 = mock(StartEvent.class);
        StartEvent start2 = mock(StartEvent.class);
        EndEvent end = mock(EndEvent.class);
        eventList.add(start1);
        eventList.add(start2);
        eventList.add(end);
        // WHEN
        eventPlayer.play();
        // THEN – startElement called twice, endElement once, no characters()
        InOrder inOrder = inOrder(interpreterMock);
        inOrder.verify(interpreterMock).startElement(start1);
        inOrder.verify(interpreterMock).startElement(start2);
        inOrder.verify(interpreterMock).endElement(end);
        verify(interpreterMock, never()).characters(any());
        verifyNoMoreInteractions(interpreterMock);
        assertEquals(3, eventPlayer.currentIndex);
    }

    /* --------------------------------------------------------------
     * Group: Large Event Sequence
     * -------------------------------------------------------------- */
    @Test
    void play_largeEventSequence() {
        // GIVEN – 12 events: 4 repetitions of Start, Body, End
        List<SaxEvent> expectedOrder = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            StartEvent s = mock(StartEvent.class);
            BodyEvent b = mock(BodyEvent.class);
            EndEvent e = mock(EndEvent.class);
            eventList.add(s);
            eventList.add(b);
            eventList.add(e);
            expectedOrder.add(s);
            expectedOrder.add(b);
            expectedOrder.add(e);
        }
        // WHEN
        eventPlayer.play();
        // THEN – verify the exact order and counts
        InOrder inOrder = inOrder(interpreterMock);
        for (int i = 0; i < expectedOrder.size(); i++) {
            SaxEvent ev = expectedOrder.get(i);
            if (ev instanceof StartEvent) {
                inOrder.verify(interpreterMock).startElement((StartEvent) ev);
            } else if (ev instanceof BodyEvent) {
                inOrder.verify(interpreterMock).characters((BodyEvent) ev);
            } else if (ev instanceof EndEvent) {
                inOrder.verify(interpreterMock).endElement((EndEvent) ev);
            }
        }
        verifyNoMoreInteractions(interpreterMock);
        assertEquals(12, eventPlayer.currentIndex);
    }

    /* --------------------------------------------------------------
     * Group: Repeated Play Calls
     * -------------------------------------------------------------- */
    @Test
    void play_repeatedCallsResetCurrentIndex() {
        // GIVEN – a standard three‑event list
        StartEvent start = mock(StartEvent.class);
        BodyEvent body = mock(BodyEvent.class);
        EndEvent end = mock(EndEvent.class);
        eventList.add(start);
        eventList.add(body);
        eventList.add(end);
        // FIRST CALL
        eventPlayer.play();
        InOrder firstOrder = inOrder(interpreterMock);
        firstOrder.verify(interpreterMock).startElement(start);
        firstOrder.verify(interpreterMock).characters(body);
        firstOrder.verify(interpreterMock).endElement(end);
        verifyNoMoreInteractions(interpreterMock);
        assertEquals(3, eventPlayer.currentIndex);
        // RESET mock interactions for the second round
        reset(interpreterMock);
        // SECOND CALL
        eventPlayer.play();
        InOrder secondOrder = inOrder(interpreterMock);
        secondOrder.verify(interpreterMock).startElement(start);
        secondOrder.verify(interpreterMock).characters(body);
        secondOrder.verify(interpreterMock).endElement(end);
        verifyNoMoreInteractions(interpreterMock);
        assertEquals(3, eventPlayer.currentIndex);
    }

    /* --------------------------------------------------------------
     * Group: Null Interpreter
     * -------------------------------------------------------------- */
    @Test
    void play_nullInterpreter_throwsNullPointerException() {
        // GIVEN – EventPlayer constructed with a null interpreter and a non‑empty list
        List<SaxEvent> list = new ArrayList<>();
        StartEvent start = mock(StartEvent.class);
        list.add(start);
        EventPlayer playerWithNullInterpreter = new EventPlayer(null, list);
        // WHEN / THEN – NPE is expected when the first StartEvent is processed
        assertThrows(NullPointerException.class, playerWithNullInterpreter::play);
    }
}
