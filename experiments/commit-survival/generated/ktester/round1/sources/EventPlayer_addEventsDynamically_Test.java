package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class EventPlayer_addEventsDynamically_Test {

    // -------------------------------------------------------------------------
    @Mock
    SaxEventInterpreter // dependency of EventPlayer
    mockInterpreter;

    // the list used by the EventPlayer instance
    private List<SaxEvent> backingList;

    // class under test
    private EventPlayer eventPlayer;

    @BeforeEach
    void setupBeforeEach() {
        backingList = new ArrayList<>();
        eventPlayer = new EventPlayer(mockInterpreter, backingList);
        // package‑private field – can be accessed directly
        eventPlayer.currentIndex = 0;
    }

    @AfterEach
    void teardownAfterEach() {
        backingList.clear();
        eventPlayer = null;
    }

    /**
     * Convert a textual token like "StartEvent" into a concrete SaxEvent instance.
     */
    private static SaxEvent tokenToEvent(String token) {
        return switch(token) {
            case "StartEvent" ->
                startEvent();
            case "EndEvent" ->
                endEvent();
            case "BodyEvent" ->
                bodyEvent();
            case "null" ->
                null;
            default ->
                throw new IllegalArgumentException("Unsupported token: " + token);
        };
    }

    /**
     * Build a list of SaxEvent objects from a JSON‑style string such as "[StartEvent, EndEvent]".
     */
    private static List<SaxEvent> parseEventList(String jsonArray) {
        String trimmed = jsonArray.trim();
        if (trimmed.equals("[]")) {
            return Collections.emptyList();
        }
        // remove surrounding brackets
        String inner = trimmed.substring(1, trimmed.length() - 1);
        String[] parts = inner.split(",");
        List<SaxEvent> result = new ArrayList<>();
        for (String part : parts) {
            result.add(tokenToEvent(part.trim()));
        }
        return result;
    }

    /**
     * Use reflection to replace the final `saxEvents` field – needed for some exceptional tests.
     */
    private static void setSaxEventsField(EventPlayer player, List<SaxEvent> newList) throws Exception {
        Field f = EventPlayer.class.getDeclaredField("saxEvents");
        f.setAccessible(true);
        // remove final modifier (works on most JVMs for test purposes)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(player, newList);
    }

    // ---------- Normal insertion scenarios ----------
    private static Stream<Arguments> normalInsertionProvider() {
        return Stream.of(// Insert into empty list at index 0
        Arguments.of(// initial
        List.of(), // currentIdx
        0, // toAdd
        List.of(startEvent(), endEvent()), // offset
        0, // expected
        List.of(startEvent(), endEvent())), // Insert in the middle
        Arguments.of(// initial
        List.of(startEvent(), endEvent(), bodyEvent()), // currentIdx
        1, // toAdd
        List.of(startEvent(), endEvent()), // offset (index = 2)
        1, List.of(startEvent(), endEvent(), startEvent(), endEvent(), // expected
        bodyEvent())), // Append at the end
        Arguments.of(// initial
        List.of(startEvent(), bodyEvent()), // currentIdx (after last)
        2, // toAdd
        List.of(endEvent()), // offset
        0, // expected
        List.of(startEvent(), bodyEvent(), endEvent())), // Empty addition – list unchanged
        Arguments.of(// initial
        List.of(startEvent()), // currentIdx
        0, // toAdd
        List.of(), // offset
        0, // expected
        List.of(startEvent())), // Negative offset that moves insertion to the front
        Arguments.of(// initial
        List.of(startEvent()), // currentIdx
        1, // toAdd
        List.of(endEvent()), // offset (index = 0)
        -1, // expected
        List.of(endEvent(), startEvent())));
    }

    // ---------- Exception scenarios ----------
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Negative offset leads to negative insertion index
        Arguments.of(// initial
        List.of(startEvent()), // currentIdx
        0, // toAdd
        List.of(endEvent()), // offset
        -1, IndexOutOfBoundsException.class), // Offset larger than list size
        Arguments.of(// initial
        List.of(startEvent()), // currentIdx
        1, // toAdd
        List.of(endEvent()), // offset
        5, IndexOutOfBoundsException.class), // Null event list
        Arguments.of(// initial
        List.of(startEvent()), // currentIdx
        0, // toAdd
        null, // offset
        0, NullPointerException.class));
    }

    // ---------- Boundary index insertion ----------
    private static Stream<Arguments> boundaryProvider() {
        return Stream.of(// Insertion index equals list size (append)
        Arguments.of(// initial
        List.of(startEvent(), bodyEvent()), // currentIdx
        1, // toAdd
        List.of(endEvent()), // offset (index = 2)
        1, List.of(startEvent(), bodyEvent(), endEvent())), // Insertion at the very beginning
        Arguments.of(// initial
        List.of(bodyEvent()), // currentIdx
        1, // toAdd
        List.of(startEvent()), // offset (index = 0)
        -1, List.of(startEvent(), bodyEvent())));
    }

    // ---------- CurrentIndex influence ----------
    private static Stream<Arguments> currentIndexInfluenceProvider() {
        return Stream.of(// currentIndex = 2, offset -1 => index 1
        Arguments.of(// initial
        List.of(startEvent(), endEvent(), bodyEvent()), // currentIdx
        2, // toAdd
        List.of(startEvent()), // offset
        -1, List.of(startEvent(), startEvent(), endEvent(), bodyEvent())), // currentIndex = 1, offset 0 => insert after first element
        Arguments.of(// initial
        List.of(startEvent()), // currentIdx
        1, // toAdd
        List.of(bodyEvent(), endEvent()), // offset
        0, List.of(startEvent(), bodyEvent(), endEvent())));
    }

    /* --------------------------------------------------------------------- *
     *  Helper factories for the concrete event types.  They use the minimal
     *  constructor signatures required by the real classes, supplying null or
     *  empty values where appropriate.
     * --------------------------------------------------------------------- */
    private static StartEvent startEvent() {
        return mock(StartEvent.class);
    }

    private static EndEvent endEvent() {
        return mock(EndEvent.class);
    }

    private static BodyEvent bodyEvent() {
        return mock(BodyEvent.class);
    }

    @Test
    void addEventsDynamically_InsertsAtBeginningWhenOffsetZero() {
        eventPlayer.currentIndex = 0;
        List<SaxEvent> toAdd = List.of(mock(SaxEvent.class), mock(SaxEvent.class));
        eventPlayer.addEventsDynamically(toAdd, 0);
        assertEquals(2, backingList.size(), "Two events should have been added");
        assertSame(toAdd.get(0), backingList.get(0));
        assertSame(toAdd.get(1), backingList.get(1));
    }

    @Test
    void addEventsDynamically_InsertsAtMiddleUsingOffset() {
        SaxEvent e1 = mock(SaxEvent.class);
        SaxEvent e2 = mock(SaxEvent.class);
        SaxEvent e3 = mock(SaxEvent.class);
        backingList.addAll(List.of(e1, e2, e3));
        eventPlayer.currentIndex = 1;
        List<SaxEvent> toAdd = List.of(mock(SaxEvent.class), mock(SaxEvent.class));
        eventPlayer.addEventsDynamically(toAdd, 1);
        assertEquals(5, backingList.size());
        assertSame(e1, backingList.get(0));
        assertSame(e2, backingList.get(1));
        assertSame(toAdd.get(0), backingList.get(2));
        assertSame(toAdd.get(1), backingList.get(3));
        assertSame(e3, backingList.get(4));
    }

    @Test
    void addEventsDynamically_AppendsWhenOffsetLeadsToEnd() {
        SaxEvent first = mock(SaxEvent.class);
        SaxEvent second = mock(SaxEvent.class);
        backingList.addAll(List.of(first, second));
        eventPlayer.currentIndex = 2;
        List<SaxEvent> toAdd = List.of(mock(SaxEvent.class));
        eventPlayer.addEventsDynamically(toAdd, 0);
        assertEquals(3, backingList.size());
        assertSame(first, backingList.get(0));
        assertSame(second, backingList.get(1));
        assertSame(toAdd.get(0), backingList.get(2));
    }

    @Test
    void addEventsDynamically_DoesNotModifyOriginalListWhenEmptyAddition() {
        SaxEvent existing = mock(SaxEvent.class);
        backingList.add(existing);
        eventPlayer.currentIndex = 0;
        eventPlayer.addEventsDynamically(List.of(), 0);
        assertEquals(1, backingList.size());
        assertSame(existing, backingList.get(0));
    }

    @ParameterizedTest(name = "[{index}] Normal insertion")
    @MethodSource("normalInsertionProvider")
    void addEventsDynamically_NormalInsertion(List<SaxEvent> initial, int currentIdx, List<SaxEvent> toAdd, int offset, List<SaxEvent> expected) {
        backingList.addAll(initial);
        eventPlayer.currentIndex = currentIdx;
        eventPlayer.addEventsDynamically(toAdd, offset);
        assertEquals(expected.size(), backingList.size(), "Resulting list size should match expected");
        for (int i = 0; i < expected.size(); i++) {
            assertSame(expected.get(i), backingList.get(i), "Element at index " + i + " should match expected");
        }
    }

    @ParameterizedTest(name = "[{index}] Exception scenario")
    @MethodSource("exceptionProvider")
    void addEventsDynamically_ExceptionScenarios(List<SaxEvent> initial, int currentIdx, List<SaxEvent> toAdd, int offset, Class<? extends Throwable> expectedException) {
        backingList.addAll(initial);
        eventPlayer.currentIndex = currentIdx;
        assertThrows(expectedException, () -> eventPlayer.addEventsDynamically(toAdd, offset));
    }

    @ParameterizedTest(name = "[{index}] Boundary insertion")
    @MethodSource("boundaryProvider")
    void addEventsDynamically_BoundaryInsertion(List<SaxEvent> initial, int currentIdx, List<SaxEvent> toAdd, int offset, List<SaxEvent> expected) {
        backingList.addAll(initial);
        eventPlayer.currentIndex = currentIdx;
        eventPlayer.addEventsDynamically(toAdd, offset);
        assertEquals(expected, backingList);
    }

    @ParameterizedTest(name = "[{index}] CurrentIndex influence")
    @MethodSource("currentIndexInfluenceProvider")
    void addEventsDynamically_CurrentIndexInfluence(List<SaxEvent> initial, int currentIdx, List<SaxEvent> toAdd, int offset, List<SaxEvent> expected) {
        backingList.addAll(initial);
        eventPlayer.currentIndex = currentIdx;
        eventPlayer.addEventsDynamically(toAdd, offset);
        assertEquals(expected, backingList);
    }

    // ---------- Null element in eventList ----------
    @Test
    void addEventsDynamically_NullElementInEventList() {
        eventPlayer.currentIndex = 0;
        List<SaxEvent> toAdd = Arrays.asList(null, startEvent());
        eventPlayer.addEventsDynamically(toAdd, 0);
        assertEquals(2, backingList.size());
        assertNull(backingList.get(0));
        assertTrue(backingList.get(1) instanceof StartEvent);
    }

    // ---------- Large event list insertion ----------
    @Test
    void addEventsDynamically_LargeEventListInsertion() {
        eventPlayer.currentIndex = 0;
        List<SaxEvent> toAdd = List.of(startEvent(), bodyEvent(), endEvent(), startEvent(), endEvent());
        eventPlayer.addEventsDynamically(toAdd, 0);
        assertEquals(toAdd, backingList);
    }

    // ---------- Exception offset beyond lower bound with non‑zero currentIndex ----------
    @Test
    void addEventsDynamically_OffsetBeyondLowerBoundWithNonZeroCurrentIndex() {
        eventPlayer.currentIndex = 1;
        List<SaxEvent> toAdd = List.of(startEvent());
        assertThrows(IndexOutOfBoundsException.class, () -> eventPlayer.addEventsDynamically(toAdd, -2));
    }

    // ---------- Null saxEvents field ----------
    @Test
    void addEventsDynamically_NullSaxEventsField() throws Exception {
        setSaxEventsField(eventPlayer, null);
        List<SaxEvent> toAdd = List.of(startEvent());
        assertThrows(NullPointerException.class, () -> eventPlayer.addEventsDynamically(toAdd, 0));
    }

    // ---------- Unmodifiable saxEvents list ----------
    @Test
    void addEventsDynamically_UnmodifiableSaxEventsList() throws Exception {
        List<SaxEvent> unmod = Collections.unmodifiableList(new ArrayList<>());
        setSaxEventsField(eventPlayer, unmod);
        List<SaxEvent> toAdd = List.of(endEvent());
        assertThrows(UnsupportedOperationException.class, () -> eventPlayer.addEventsDynamically(toAdd, 0));
    }

    // ---------- Negative currentIndex ----------
    @Test
    void addEventsDynamically_NegativeCurrentIndex() {
        eventPlayer.currentIndex = -1;
        List<SaxEvent> toAdd = List.of(bodyEvent());
        assertThrows(IndexOutOfBoundsException.class, () -> eventPlayer.addEventsDynamically(toAdd, 0));
    }

    // ---------- Integer overflow in index calculation ----------
    @Test
    void addEventsDynamically_IntegerOverflowInIndexCalculation() {
        eventPlayer.currentIndex = 1;
        List<SaxEvent> toAdd = List.of(startEvent());
        assertThrows(IndexOutOfBoundsException.class, () -> eventPlayer.addEventsDynamically(toAdd, Integer.MAX_VALUE));
    }

    // ---------- Invalid element type in eventList (ClassCastException) ----------
    @Test
    @SuppressWarnings("unchecked")
    void addEventsDynamically_InvalidElementTypeInEventList() {
        List rawList = new ArrayList<>();
        rawList.add("String not a SaxEvent");
        assertThrows(ClassCastException.class, () -> eventPlayer.addEventsDynamically(rawList, 0));
    }
}
