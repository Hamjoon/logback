package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import java.lang.reflect.Constructor;
import ch.qos.logback.core.joran.spi.ElementPath;

@ExtendWith(MockitoExtension.class)
class EventPlayer_addEventsDynamically_Test {

    /**
     * The class under test.
     */
    private EventPlayer eventPlayer;

    /**
     * A mock interpreter – the EventPlayer does not use it in the tested method,
     *  but the constructor requires a non‑null instance.
     */
    @Mock
    private SaxEventInterpreter mockInterpreter;

    /**
     * The backing list that the EventPlayer manipulates.
     */
    private List<SaxEvent> backingList;

    /**
     * Simple concrete {@link SaxEvent} used in place of anonymous subclasses.
     */
    private static final class DummySaxEvent extends SaxEvent {

        DummySaxEvent() {
            // SaxEvent constructor requires (String name, String namespace, String qName, Locator locator)
//             super("dummyName", "dummyNamespace", "dummyQName", null);
        }
    }

    /**
     * Simple data holder used by the parameterised tests.
     */
    private static final class InsertionScenario {

        private final String description;

        private final List<SaxEvent> initialList;

        private final int currentIndex;

        private final List<SaxEvent> toInsert;

        private final int offset;

        private final List<SaxEvent> expectedList;

        InsertionScenario(String description, List<SaxEvent> initialList, int currentIndex, List<SaxEvent> toInsert, int offset, List<SaxEvent> expectedList) {
            this.description = description;
            this.initialList = initialList;
            this.currentIndex = currentIndex;
            this.toInsert = toInsert;
            this.offset = offset;
            this.expectedList = expectedList;
        }

        String description() {
            return description;
        }

        List<SaxEvent> initialList() {
            return initialList;
        }

        int currentIndex() {
            return currentIndex;
        }

        List<SaxEvent> toInsert() {
            return toInsert;
        }

        int offset() {
            return offset;
        }

        List<SaxEvent> expectedList() {
            return expectedList;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh backing list for each test.
        backingList = new ArrayList<>();
        // Create the EventPlayer with the mock interpreter and the fresh list.
        eventPlayer = new EventPlayer(mockInterpreter, backingList);
        // Ensure the player starts at a known index; the field is package‑private,
        // therefore accessible from the test class (same package).
        eventPlayer.currentIndex = 0;
    }

    @AfterEach
    void teardownAfterEach() {
        eventPlayer = null;
        backingList = null;
    }

    /**
     * Provides all *valid* insertion scenarios defined in the JSON spec.
     */
    private static Stream<InsertionScenario> validInsertionScenarios() {
        return Stream.of(// case 1
        new InsertionScenario("Insert two events at index 2 (currentIndex=2, offset=0)", List.of(endEvent(), startEvent(), bodyEvent()), 2, List.of(startEvent(), bodyEvent()), 0, List.of(endEvent(), startEvent(), startEvent(), bodyEvent(), bodyEvent())), // case 2
        new InsertionScenario("Insert EndEvent after first element (currentIndex=0, offset=1)", List.of(startEvent()), 0, List.of(endEvent()), 1, List.of(startEvent(), endEvent())), // case 3 (empty insertion)
        new InsertionScenario("Empty insertion list is a no‑op (offset=2)", List.of(startEvent(), bodyEvent()), 0, List.of(), 2, List.of(startEvent(), bodyEvent())), // case 4 (insert at beginning of empty list)
        new InsertionScenario("Insert at beginning of empty list (currentIndex=0, offset=0)", List.of(), 0, List.of(startEvent(), bodyEvent()), 0, List.of(startEvent(), bodyEvent())), // case 5 (append at tail)
        new InsertionScenario("Append at tail when currentIndex equals size", List.of(startEvent(), bodyEvent(), endEvent()), 3, List.of(endEvent()), 0, List.of(startEvent(), bodyEvent(), endEvent(), endEvent())), // case 6 (preserve order)
        new InsertionScenario("Preserve order when inserting after first element", List.of(startEvent()), 0, List.of(startEvent(), bodyEvent(), endEvent()), 1, List.of(startEvent(), startEvent(), bodyEvent(), endEvent())), // case 7 (duplicate events)
        new InsertionScenario("Insert duplicate StartEvent objects (currentIndex=1, offset=0)", List.of(bodyEvent()), 1, List.of(startEvent(), startEvent()), 0, List.of(bodyEvent(), startEvent(), startEvent())));
    }

    /**
     * Provides all *invalid* parameter scenarios defined in the JSON spec.
     */
    private static Stream<Arguments> invalidParameterScenarios() {
        return Stream.of(Arguments.of("Null event list should raise NPE", null, 0, NullPointerException.class), Arguments.of("Negative offset leads to IndexOutOfBoundsException", List.of(startEvent()), -1, IndexOutOfBoundsException.class), Arguments.of("Offset beyond list size raises IndexOutOfBoundsException", List.of(endEvent()), 5, IndexOutOfBoundsException.class));
    }

    /**
     * Factory for a {@link StartEvent} with dummy arguments.
     */
    private static StartEvent startEvent() {
        try {
            Constructor<StartEvent> ctor = StartEvent.class.getDeclaredConstructor(ElementPath.class, String.class, String.class, String.class, Attributes.class, Locator.class);
            ctor.setAccessible(true);
            return ctor.newInstance(null, "start", "ns", "qName", null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Factory for a {@link BodyEvent} with dummy arguments.
     */
    private static BodyEvent bodyEvent() {
        try {
            Constructor<BodyEvent> ctor = BodyEvent.class.getDeclaredConstructor(String.class, Locator.class);
            ctor.setAccessible(true);
            return ctor.newInstance("body", null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Factory for an {@link EndEvent} with dummy arguments.
     */
    private static EndEvent endEvent() {
        try {
            Constructor<EndEvent> ctor = EndEvent.class.getDeclaredConstructor(String.class, String.class, String.class, Locator.class);
            ctor.setAccessible(true);
            return ctor.newInstance("end", "ns", "qName", null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Factory for a generic {@link SaxEvent}.
     */
//     private static DummySaxEvent dummyEvent() {
//         return startEvent();
//     }

    @Test
    void shouldInsertEventsAtCurrentIndexPlusOffset() {
        // GIVEN – an initial list with three placeholder events.
        SaxEvent first = dummyEvent();
        SaxEvent second = dummyEvent();
        SaxEvent third = dummyEvent();
        backingList.add(first);
        backingList.add(second);
        backingList.add(third);
        // Set the current index to 1 (i.e., after the first element).
        eventPlayer.currentIndex = 1;
        // AND – a list of events that we want to insert dynamically.
        SaxEvent newA = dummyEvent();
        SaxEvent newB = dummyEvent();
        List<SaxEvent> toAdd = List.of(newA, newB);
        // WHEN – we add the events with an offset of 0 (insert right after currentIndex).
        eventPlayer.addEventsDynamically(toAdd, 0);
        // THEN – the backing list should contain the new events starting at index 1.
        assertEquals(5, backingList.size(), "Backing list size after insertion");
        assertSame(first, backingList.get(0), "Element at index 0 should be unchanged");
        assertSame(newA, backingList.get(1), "First inserted element should be at index 1");
        assertSame(newB, backingList.get(2), "Second inserted element should be at index 2");
        assertSame(second, backingList.get(3), "Original element at index 1 shifts to index 3");
        assertSame(third, backingList.get(4), "Original element at index 2 shifts to index 4");
    }

    @Test
    void shouldInsertEventsWithPositiveOffset() {
        // GIVEN – an initial list with two events.
        SaxEvent a = dummyEvent();
        SaxEvent b = dummyEvent();
        backingList.add(a);
        backingList.add(b);
        // Set the current index to 0.
        eventPlayer.currentIndex = 0;
        // AND – events to insert.
        SaxEvent x = dummyEvent();
        SaxEvent y = dummyEvent();
        List<SaxEvent> toAdd = List.of(x, y);
        // WHEN – we add the events with an offset of 1 (insert after the element at index 1).
        eventPlayer.addEventsDynamically(toAdd, 1);
        // THEN – the list should be: a, b, x, y
        assertEquals(4, backingList.size(), "Size after insertion with offset");
        assertSame(a, backingList.get(0));
        assertSame(b, backingList.get(1));
        assertSame(x, backingList.get(2));
        assertSame(y, backingList.get(3));
    }

    @Test
    void shouldHandleEmptyInsertionListGracefully() {
        // GIVEN – a non‑empty backing list.
        SaxEvent only = dummyEvent();
        backingList.add(only);
        eventPlayer.currentIndex = 0;
        // WHEN – an empty list is added.
        eventPlayer.addEventsDynamically(List.of(), 0);
        // THEN – the original list remains unchanged.
        assertEquals(1, backingList.size());
        assertSame(only, backingList.get(0));
    }

    @Test
    void shouldThrowIndexOutOfBoundsWhenInsertionPositionIsInvalid() {
        // GIVEN – an empty backing list and currentIndex = 0.
        eventPlayer.currentIndex = 0;
        // AND – a non‑empty list to add.
        SaxEvent ev = dummyEvent();
        List<SaxEvent> toAdd = List.of(ev);
        // WHEN / THEN – adding with an offset that results in a negative index
        // (e.g., offset = -1) should propagate the standard IndexOutOfBoundsException.
        assertThrows(IndexOutOfBoundsException.class, () -> eventPlayer.addEventsDynamically(toAdd, -1));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validInsertionScenarios")
    void shouldInsertEventsAccordingToSpecification(InsertionScenario scenario) {
        // GIVEN – initialise the backing list with the scenario's initial content.
        backingList.clear();
        backingList.addAll(scenario.initialList());
        // Set the required current index.
        eventPlayer.currentIndex = scenario.currentIndex();
        // WHEN – perform the dynamic insertion.
        eventPlayer.addEventsDynamically(scenario.toInsert(), scenario.offset());
        // THEN – verify the final state matches the expected list (object identity).
        assertEquals(scenario.expectedList().size(), backingList.size(), "Resulting list size should match expected");
        for (int i = 0; i < scenario.expectedList().size(); i++) {
            assertSame(scenario.expectedList().get(i), backingList.get(i), "Element at index " + i + " does not match expected");
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidParameterScenarios")
    void shouldRejectInvalidParameters(String description, List<SaxEvent> toInsert, int offset, Class<? extends Throwable> expectedException) {
        // GIVEN – a non‑empty backing list and a known currentIndex.
        backingList.add(startEvent());
        eventPlayer.currentIndex = 0;
        // WHEN / THEN – the method must throw the expected exception.
        assertThrows(expectedException, () -> eventPlayer.addEventsDynamically(toInsert, offset), description);
    }

    @Test
    void shouldThrowWhenInternalSaxEventsIsNull() throws Exception {
        // GIVEN – replace the final `saxEvents` field with null via reflection.
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        saxEventsField.set(eventPlayer, null);
        // AND – a non‑null list to insert.
        List<SaxEvent> toAdd = List.of(startEvent());
        // WHEN / THEN – a NullPointerException is expected because addAll is invoked on null.
        assertThrows(NullPointerException.class, () -> eventPlayer.addEventsDynamically(toAdd, 0));
    }

    @Test
    void shouldThrowWhenSaxEventsIsUnmodifiable() throws Exception {
        // GIVEN – replace the internal list with an unmodifiable wrapper.
        List<SaxEvent> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        saxEventsField.set(eventPlayer, unmodifiable);
        // AND – a list to insert.
        List<SaxEvent> toAdd = List.of(endEvent());
        // WHEN / THEN – the underlying addAll call throws UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> eventPlayer.addEventsDynamically(toAdd, 0));
    }

    @Test
    void shouldThrowWhenOffsetAdditionOverflows() {
        // GIVEN – set a safe currentIndex.
        eventPlayer.currentIndex = 1;
        // AND – a list with a single event.
        List<SaxEvent> toAdd = List.of(bodyEvent());
        // WHEN / THEN – the massive offset causes integer overflow → negative index → IOBE.
        assertThrows(IndexOutOfBoundsException.class, () -> eventPlayer.addEventsDynamically(toAdd, Integer.MAX_VALUE));
    }
}