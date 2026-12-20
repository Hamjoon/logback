package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class EventPlayer_getCopyOfPlayerEventList_Test {

    @Mock
    private SaxEventInterpreter // dependency of EventPlayer
    mockInterpreter;

    private List<SaxEvent> originalEvents;

    private EventPlayer eventPlayer;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a deterministic list of mocked SaxEvent objects.
        originalEvents = new ArrayList<>();
        originalEvents.add(Mockito.mock(SaxEvent.class));
        originalEvents.add(Mockito.mock(SaxEvent.class));
        originalEvents.add(Mockito.mock(SaxEvent.class));
        // Instantiate the class under test with the mocked interpreter and the list.
        eventPlayer = new EventPlayer(mockInterpreter, originalEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps test hygiene.
        originalEvents = null;
        eventPlayer = null;
    }

    private static Stream<List<SaxEvent>> eventListsProvider() {
        List<SaxEvent> nonEmpty = new ArrayList<>();
        nonEmpty.add(Mockito.mock(SaxEvent.class));
        nonEmpty.add(Mockito.mock(SaxEvent.class));
        List<SaxEvent> empty = new ArrayList<>();
        return Stream.of(empty, nonEmpty);
    }

    @Test
    void getCopyOfPlayerEventList_returnsNewListWithSameContent() {
        // WHEN
        List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
        // THEN – the copy should contain the same elements in the same order.
        assertEquals(originalEvents.size(), copy.size(), "Copy should have the same size as the original list");
        assertIterableEquals(originalEvents, copy, "Copy should contain the same events as the original list");
        // AND – the returned list must be a different instance.
        assertNotSame(originalEvents, copy, "Returned list should be a new instance, not the original list");
        // MODIFY the copy and ensure the original list is unaffected.
        copy.remove(0);
        assertEquals(3, originalEvents.size(), "Original list size must remain unchanged after mutating the copy");
        assertEquals(2, copy.size(), "Copy size reflects the mutation performed on it");
    }

    @Test
    void getCopyOfPlayerEventList_isIndependentFromSubsequentModifications() {
        // WHEN
        List<SaxEvent> firstCopy = eventPlayer.getCopyOfPlayerEventList();
        // Mutate the original list after the first copy was taken.
        originalEvents.add(Mockito.mock(SaxEvent.class));
        // THEN – the first copy should not see the newly added element.
        assertEquals(3, firstCopy.size(), "First copy should not reflect changes made to the original after it was created");
        // A new call should now see the updated size.
        List<SaxEvent> secondCopy = eventPlayer.getCopyOfPlayerEventList();
        assertEquals(4, secondCopy.size(), "Second copy should reflect the current state of the original list");
    }

    @Test
    void getCopyOfPlayerEventList_returnsEmptyListWhenInternalIsEmpty() {
        // GIVEN – an EventPlayer whose internal list is empty
        List<SaxEvent> emptyList = new ArrayList<>();
        EventPlayer emptyPlayer = new EventPlayer(mockInterpreter, emptyList);
        // WHEN
        List<SaxEvent> copy = emptyPlayer.getCopyOfPlayerEventList();
        // THEN – copy is a distinct empty ArrayList
        assertNotNull(copy, "Copy must not be null");
        assertTrue(copy.isEmpty(), "Copy of an empty internal list should also be empty");
        assertNotSame(emptyList, copy, "Returned list must be a new instance, not the original empty list");
    }

    @Test
    void getCopyOfPlayerEventList_returnsMutableArrayList() {
        // WHEN
        List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
        // THEN – the concrete type is java.util.ArrayList
        assertTrue(copy instanceof ArrayList, "Returned list should be an instance of java.util.ArrayList");
        // AND – it supports mutation without throwing UnsupportedOperationException
        SaxEvent extra = Mockito.mock(SaxEvent.class);
        assertDoesNotThrow(() -> copy.add(extra), "Adding an element to the returned list should not throw");
        assertEquals(4, copy.size(), "List size should reflect the added element");
    }

    @Test
    void getCopyOfPlayerEventList_throwsNPE_whenInternalListIsNull() {
        // GIVEN – construct EventPlayer with a null internal list.
        // (Assuming the constructor does not guard against null.)
        EventPlayer playerWithNull = new EventPlayer(mockInterpreter, null);
        // WHEN / THEN – invoking the method must throw NullPointerException
        assertThrows(NullPointerException.class, playerWithNull::getCopyOfPlayerEventList, "Calling getCopyOfPlayerEventList when saxEvents is null should throw NPE");
    }

    @ParameterizedTest(name = "Copy preserves size {0}")
    @MethodSource("eventListsProvider")
    void getCopyOfPlayerEventList_preservesSizeAndOrder(List<SaxEvent> source) {
        // GIVEN
        EventPlayer player = new EventPlayer(mockInterpreter, source);
        // WHEN
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();
        // THEN
        assertEquals(source.size(), copy.size(), "Copy size must match the source list size");
        assertIterableEquals(source, copy, "Copy must preserve element order and equality");
        assertNotSame(source, copy, "Copy must be a different instance from the source list");
    }
}
