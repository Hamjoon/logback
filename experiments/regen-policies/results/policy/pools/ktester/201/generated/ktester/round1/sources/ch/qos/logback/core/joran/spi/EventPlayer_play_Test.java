package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.xml.sax.Locator;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

@ExtendWith(MockitoExtension.class)
class EventPlayer_play_Test {

    // -----------------------------------------------------------------------
    @Mock
    private SaxEventInterpreter // mocked dependency
    interpreterMock;

    // the list supplied to the player
    private List<SaxEvent> eventList;

    // class under test
    private EventPlayer eventPlayer;

    /**
     * A concrete {@link SaxEvent} subclass that the {@link EventPlayer}
     * does not recognise.  It simply forwards the required arguments to the
     * {@code SaxEvent} super‑constructor.
     */
    static class UnknownEvent extends SaxEvent {

        UnknownEvent() {
//             super("unknown", null, null, (Locator) null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        eventList = new ArrayList<>();
        eventPlayer = new EventPlayer(interpreterMock, eventList);
    }

    @AfterEach
    void teardownAfterEach() {
        eventList.clear();
        eventPlayer = null;
    }

    private static Stream<Arguments> startEventScenarios() {
        return Stream.of(Arguments.of("single StartEvent", List.of(newStartEvent("elem1")), 1), Arguments.of("two consecutive StartEvents", List.of(newStartEvent("elem1"), newStartEvent("elem2")), 2));
    }

    private static Stream<Arguments> bodyEventScenarios() {
        return Stream.of(Arguments.of("single BodyEvent", List.of(newBodyEvent("txt")), 1), Arguments.of("two consecutive BodyEvents", List.of(newBodyEvent("a"), newBodyEvent("b")), 2));
    }

    private static Stream<Arguments> endEventScenarios() {
        return Stream.of(Arguments.of("single EndEvent", List.of(newEndEvent("elem")), 1), Arguments.of("three consecutive EndEvents", List.of(newEndEvent("e1"), newEndEvent("e2"), newEndEvent("e3")), 3));
    }

    private static Stream<Arguments> mixedEventScenarios() {
        return Stream.of(// Simple start‑body‑end sequence
        Arguments.of("Start, Body, End", List.of(newStartEvent("e"), newBodyEvent("x"), newEndEvent("e")), List.of("start", "body", "end")), // More complex mixture
        Arguments.of("Start, Start, Body, End, End", List.of(newStartEvent("a"), newStartEvent("b"), newBodyEvent("c"), newEndEvent("b"), newEndEvent("a")), List.of("start", "start", "body", "end", "end")));
    }

    private static StartEvent newStartEvent(String elementName) {
        try {
            var ctor = StartEvent.class.getDeclaredConstructor(ElementPath.class, String.class, String.class, String.class, Attributes.class, Locator.class);
            ctor.setAccessible(true);
            return ctor.newInstance(new ElementPath(), elementName, null, null, new AttributesImpl(), null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static BodyEvent newBodyEvent(String text) {
        try {
            var ctor = BodyEvent.class.getDeclaredConstructor(String.class, Locator.class);
            ctor.setAccessible(true);
            return ctor.newInstance(text, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static EndEvent newEndEvent(String elementName) {
        try {
            var ctor = EndEvent.class.getDeclaredConstructor(String.class, String.class, String.class, Locator.class);
            ctor.setAccessible(true);
            return ctor.newInstance(elementName, null, null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns a mock {@link SaxEvent} that is *not* a {@link StartEvent},
     * {@link BodyEvent} or {@link EndEvent}.  The {@code EventPlayer} should
     * simply ignore it.
     */
    private static SaxEvent newUnknownEvent() {
        return mock(SaxEvent.class);
    }

    // -----------------------------------------------------------------------
    @Test
    void play_invokesInterpreterMethodsInCorrectOrder() {
        // GIVEN – a list containing one StartEvent, one BodyEvent and one EndEvent
        StartEvent start = newStartEvent("testElement");
        BodyEvent body = newBodyEvent("some text");
        EndEvent end = newEndEvent("testElement");
        eventList.add(start);
        eventList.add(body);
        eventList.add(end);
        // WHEN – the player processes the events
        eventPlayer.play();
        // THEN – the interpreter should receive calls in the same order
        InOrder inOrder = inOrder(interpreterMock);
        inOrder.verify(interpreterMock).startElement(start);
        inOrder.verify(interpreterMock).characters(body);
        inOrder.verify(interpreterMock).endElement(end);
        verifyNoMoreInteractions(interpreterMock);
    }

    @Test
    void play_withEmptyEventListDoesNotInteractWithInterpreter() {
        // GIVEN – an empty list (already provided by setup)
        // WHEN
        eventPlayer.play();
        // THEN – interpreter should never be called
        verifyNoInteractions(interpreterMock);
    }

    @Test
    void play_ignoresUnknownEventTypes() {
        // GIVEN – a mock SaxEvent that the player does not recognise
        SaxEvent unknown = newUnknownEvent();
        eventList.add(unknown);
        // WHEN
        eventPlayer.play();
        // THEN – interpreter should not be invoked at all
        verifyNoInteractions(interpreterMock);
    }

    // ---- StartEvent handling ------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("startEventScenarios")
    void play_startEventHandling(String description, List<SaxEvent> events, int expectedCalls) {
        eventList.addAll(events);
        eventPlayer.play();
        verify(interpreterMock, times(expectedCalls)).startElement(any(StartEvent.class));
        verifyNoMoreInteractions(interpreterMock);
    }

    // ---- BodyEvent handling -------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("bodyEventScenarios")
    void play_bodyEventHandling(String description, List<SaxEvent> events, int expectedCalls) {
        eventList.addAll(events);
        eventPlayer.play();
        verify(interpreterMock, times(expectedCalls)).characters(any(BodyEvent.class));
        verifyNoMoreInteractions(interpreterMock);
    }

    // ---- EndEvent handling --------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("endEventScenarios")
    void play_endEventHandling(String description, List<SaxEvent> events, int expectedCalls) {
        eventList.addAll(events);
        eventPlayer.play();
        verify(interpreterMock, times(expectedCalls)).endElement(any(EndEvent.class));
        verifyNoMoreInteractions(interpreterMock);
    }

    // ---- Mixed events sequence -----------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mixedEventScenarios")
    void play_mixedEventSequence(String description, List<SaxEvent> events, List<String> expectedOrder) {
        eventList.addAll(events);
        eventPlayer.play();
        InOrder inOrder = inOrder(interpreterMock);
        for (String methodName : expectedOrder) {
            switch(methodName) {
                case "start":
                    inOrder.verify(interpreterMock).startElement(any(StartEvent.class));
                    break;
                case "body":
                    inOrder.verify(interpreterMock).characters(any(BodyEvent.class));
                    break;
                case "end":
                    inOrder.verify(interpreterMock).endElement(any(EndEvent.class));
                    break;
                default:
                    fail("Unexpected method name in expectedOrder: " + methodName);
            }
        }
        verifyNoMoreInteractions(interpreterMock);
    }

    @Test
    void play_nullSaxEvents_throwsNullPointerException() {
        // GIVEN – construct player with a null event list
        EventPlayer playerWithNullList = new EventPlayer(interpreterMock, null);
        // WHEN / THEN – NPE is expected when play() accesses the list
        assertThrows(NullPointerException.class, playerWithNullList::play);
    }

    @Test
    void play_nullInterpreter_throwsNullPointerException() {
        // GIVEN – a valid list but a null interpreter
        EventPlayer playerWithNullInterpreter = new EventPlayer(null, new ArrayList<>());
        // add a valid event so that play() will attempt to invoke the interpreter
        playerWithNullInterpreter.getCopyOfPlayerEventList().add(newStartEvent("elem"));
        // WHEN / THEN – NPE when the first event is processed
        assertThrows(NullPointerException.class, playerWithNullInterpreter::play);
    }

    @Test
    void play_interpreterThrowsOnStart_propagatesException() {
        // GIVEN – interpreter.startElement throws IllegalArgumentException
        doThrow(new IllegalArgumentException("boom")).when(interpreterMock).startElement(any(StartEvent.class));
        eventList.add(newStartEvent("e"));
        // WHEN / THEN – the exception bubbles out of play()
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> eventPlayer.play());
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void play_interpreterThrowsOnBody_propagatesException() {
        // GIVEN – interpreter.characters throws IllegalStateException
        doThrow(new IllegalStateException("body error")).when(interpreterMock).characters(any(BodyEvent.class));
        eventList.add(newBodyEvent("x"));
        // WHEN / THEN – the exception propagates
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> eventPlayer.play());
        assertEquals("body error", ex.getMessage());
    }

    @Test
    void play_interpreterThrowsOnEnd_propagatesException() {
        // GIVEN – interpreter.endElement throws RuntimeException
        doThrow(new RuntimeException("end error")).when(interpreterMock).endElement(any(EndEvent.class));
        eventList.add(newEndEvent("e"));
        // WHEN / THEN – the exception propagates
        RuntimeException ex = assertThrows(RuntimeException.class, () -> eventPlayer.play());
        assertEquals("end error", ex.getMessage());
    }
}