package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Collections;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventPlayer_getCopyOfPlayerEventList_Test {

    /**
     * The EventPlayer instance under test.
     */
    private EventPlayer eventPlayer;

    /**
     * The original list that backs the EventPlayer.
     */
    private List<SaxEvent> originalEventList;

    /**
     * Mocked interpreter – its behaviour is irrelevant for this test.
     */
    @Mock
    private SaxEventInterpreter mockInterpreter;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a mutable list with a few concrete SaxEvent objects.
        originalEventList = new ArrayList<>();
        // The concrete event classes (StartEvent, BodyEvent, EndEvent) have
        // package‑private constructors, so we use Mockito to create simple
        // SaxEvent mock instances instead.
        SaxEvent start = mock(SaxEvent.class);
        SaxEvent body = mock(SaxEvent.class);
        SaxEvent end = mock(SaxEvent.class);
        originalEventList.add(start);
        originalEventList.add(body);
        originalEventList.add(end);
        // Create the EventPlayer using the mocked interpreter and the prepared list.
        eventPlayer = new EventPlayer(mockInterpreter, originalEventList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help garbage collection; not strictly required.
        eventPlayer = null;
        originalEventList = null;
    }

    @Test
    @DisplayName("getCopyOfPlayerEventList returns a new list with the same elements")
    void testGetCopyOfPlayerEventListReturnsCopy() {
        // GIVEN – the EventPlayer has been initialised in @BeforeEach.
        // WHEN
        List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
        // THEN
        // The copy should contain the same elements in the same order.
        assertEquals(originalEventList, copy, "The copy should be equal to the original list of events");
        // The copy must be a different instance (i.e., a true copy).
        assertNotSame(originalEventList, copy, "The returned list should be a new instance, not the original list");
    }

    @Test
    @DisplayName("Modifying the returned list does not affect the EventPlayer's internal list")
    void testReturnedListIsIndependent() {
        // GIVEN
        List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
        // WHEN – mutate the returned list
        copy.clear();
        copy.add(mock(SaxEvent.class));
        // THEN – the internal list inside EventPlayer must remain unchanged.
        List<SaxEvent> internalCopy = eventPlayer.getCopyOfPlayerEventList();
        assertEquals(3, internalCopy.size(), "Internal list size should stay unchanged after mutating the returned copy");
        // The first element should still be the original StartEvent instance.
        assertSame(originalEventList.get(0), internalCopy.get(0), "First element of internal list should remain the original StartEvent");
    }

    @Test
    @DisplayName("Returned list contains the exact same object references as the internal list")
    void testReturnedListContainsSameReferences() {
        List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
        // verify each element is the same reference (==) as in the original list
        for (int i = 0; i < originalEventList.size(); i++) {
            assertSame(originalEventList.get(i), copy.get(i), "Element at index " + i + " should be the same object reference");
        }
    }

    @Test
    @DisplayName("Adding an element to the copy does not change the internal list size")
    void testAddingToCopyDoesNotAffectInternal() {
        // GIVEN
        List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
        // WHEN
        copy.add(mock(SaxEvent.class));
        // THEN
        assertEquals(4, copy.size(), "Copy should now contain 4 elements");
        assertEquals(3, eventPlayer.getCopyOfPlayerEventList().size(), "Internal list must still contain the original 3 elements");
    }

    @Test
    @DisplayName("Removing an element from the copy does not affect the internal list")
    void testRemovingFromCopyDoesNotAffectInternal() {
        // GIVEN
        List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
        // WHEN
        SaxEvent removed = copy.remove(0);
        // THEN
        assertEquals(2, copy.size(), "Copy should now contain 2 elements");
        assertEquals(3, eventPlayer.getCopyOfPlayerEventList().size(), "Internal list must still contain the original 3 elements");
        // the original first element should still be present internally
        assertSame(originalEventList.get(0), eventPlayer.getCopyOfPlayerEventList().get(0), "Internal first element should remain unchanged");
        assertSame(removed, originalEventList.get(0), "Removed element should be the same instance as the original first event");
    }

    @Test
    @DisplayName("Empty internal list yields an empty copy (not null)")
    void testEmptyInternalListReturnsEmptyCopy() {
        // GIVEN – an EventPlayer whose internal list is empty
        EventPlayer emptyPlayer = new EventPlayer(mockInterpreter, Collections.emptyList());
        // WHEN
        List<SaxEvent> copy = emptyPlayer.getCopyOfPlayerEventList();
        // THEN
        assertNotNull(copy, "The returned list must not be null");
        assertTrue(copy.isEmpty(), "The returned list should be empty when the internal list is empty");
        assertNotSame(Collections.emptyList(), copy, "Even for an empty list, a new mutable instance should be returned");
    }

    @Test
    @DisplayName("Null internal list causes NullPointerException")
    void testNullInternalListThrowsNPE() throws Exception {
        // GIVEN – force the private field `saxEvents` to null via reflection
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        saxEventsField.set(eventPlayer, null);
        // WHEN / THEN – invoking the method should throw NPE
        assertThrows(NullPointerException.class, () -> eventPlayer.getCopyOfPlayerEventList(), "Calling getCopyOfPlayerEventList() when internal list is null should throw NPE");
    }
}
