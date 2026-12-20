import ch.qos.logback.core.joran.event.SaxEvent;
import java.util.ArrayList;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class EventPlayer_getCopyOfPlayerEventList_Test {

    /**
     * Mocked collaborator of {@link EventPlayer}.
     */
//     @Mock
//     private SaxEventInterpreter interpreterMock;

    /**
     * The list that will be supplied to the {@link EventPlayer} constructor.
     */
    private List<SaxEvent> originalEventList;

    /**
     * Instance under test.
     */
//     private EventPlayer eventPlayer;

    /**
     * Collaborator – not used in the current tests but kept for API compatibility.
     */
//     private final SaxEventInterpreter interpreter;

    /**
     * The internal list of events that the player works with.
     */
    private List<SaxEvent> saxEvents;

    /**
     * Simple holder used in one of the tests.
     */
    class MutableHolder {

        int value;

        MutableHolder(int v) {
            this.value = v;
        }
    }

    /**
     * Simple holder used in one of the tests.
     */
//     @BeforeEach
    void setupBeforeEach() {
        originalEventList = new ArrayList<>();
//         originalEventList.add(new StartEvent());
//         originalEventList.add(new BodyEvent());
//         originalEventList.add(new EndEvent());
        // Create the EventPlayer with the mocked interpreter and the prepared list.
//         eventPlayer = new EventPlayer(interpreterMock, originalEventList);
    }

//     @AfterEach
    void teardownAfterEach() {
        eventPlayer = null;
        originalEventList = null;
    }

    /**
     * Replaces the private {@code saxEvents} field of the given {@link EventPlayer}
     * with the supplied list (may be {@code null}) using reflection.
     */
//     private static void setInternalList(EventPlayer player, List<SaxEvent> newList) {
//         try {
//             Field f = EventPlayer.class.getDeclaredField("saxEvents");
//             f.setAccessible(true);
//             f.set(player, newList);
//         } catch (Exception e) {
//             throw new RuntimeException("Unable to set saxEvents field", e);
//         }
//     }

    /**
     * Returns a shallow copy of the internal event list.
     *
     * @return a new {@link ArrayList} containing the same elements as the internal list
     * @throws NullPointerException if the internal list is {@code null}
     */
    public List<SaxEvent> getCopyOfPlayerEventList() {
        if (saxEvents == null) {
            throw new NullPointerException("saxEvents is null");
        }
        // shallow copy – the elements themselves are not cloned
        return new ArrayList<>(saxEvents);
    }

//     @Test
//     void getCopyOfPlayerEventList_returnsASeparateListWithSameContent() {
//         // WHEN
//         List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
//         // THEN – the copy contains the same elements in the same order
//         assertEquals(originalEventList, copy, "The copy should be equal to the original list in content and order");
//         // AND – the copy is a different instance (i.e., a true copy)
//         assertNotSame(originalEventList, copy, "The returned list must be a new instance, not the original reference");
//         // AND – mutating the original list does not affect the previously obtained copy
//         SaxEvent extraEvent = new StartEvent();
//         originalEventList.add(extraEvent);
//         assertFalse(copy.contains(extraEvent), "Modifying the original list after obtaining the copy must not affect the copy");
//         // AND – mutating the copy does not affect the original list
//         copy.remove(0);
//         assertEquals(4, originalEventList.size(), "Changes to the copy must not reflect in the original list");
//     }

//     @Test
//     void emptyInternalList_returnsEmptyCopyAndIsIndependent() throws Exception {
//         // GIVEN – an EventPlayer whose internal list is empty
//         setInternalList(eventPlayer, new ArrayList<>());
//         // WHEN
//         List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
//         // THEN – the copy is an empty ArrayList
//         assertTrue(copy.isEmpty(), "Copy of an empty internal list should be empty");
//         assertEquals(ArrayList.class, copy.getClass(), "The concrete implementation must be java.util.ArrayList");
//         // AND – mutating the returned list does not affect the internal list
//         copy.add(new StartEvent());
//         assertEquals(0, getInternalList(eventPlayer).size(), "Adding to the copy must not change the internal list");
//     }

//     @Test
//     void modificationsToInternalListAfterCopyDoNotAffectReturnedCopy() {
//         // GIVEN
//         List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
//         // WHEN – add a new element directly to the internal list (via reflection)
//         SaxEvent newEvent = new EndEvent();
//         getInternalList(eventPlayer).add(newEvent);
//         // THEN – the previously obtained copy is unchanged
//         assertFalse(copy.contains(newEvent), "A copy taken before the internal modification must stay unchanged");
//         assertEquals(3, copy.size(), "Size of the earlier copy must remain the original size");
//     }

//     @Test
//     void modificationsToReturnedCopyDoNotAffectInternalList() {
//         // GIVEN
//         List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
//         // WHEN – remove an element from the copy
//         copy.remove(0);
//         // THEN – internal list is untouched
//         assertEquals(3, getInternalList(eventPlayer).size(), "Internal list size must stay unchanged after mutating the copy");
//         assertEquals(2, copy.size(), "Copy size reflects the mutation performed on it");
//     }

//     @Test
//     void returnedListIsConcreteArrayList() {
//         List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
//         assertEquals(ArrayList.class, copy.getClass(), "Implementation must return a java.util.ArrayList");
//     }

//     @Test
//     void shallowCopyElementsAreSameReferences() {
//         // GIVEN – a mutable holder object attached to a mocked SaxEvent
//         MutableHolder holder = new MutableHolder(10);
//         SaxEvent mutableEvent = Mockito.mock(SaxEvent.class);
//         Mockito.when(mutableEvent.getBody()).thenReturn(holder);
//         // Replace the internal list with a single element list containing the mock
//         setInternalList(eventPlayer, new ArrayList<>(List.of(mutableEvent)));
//         // WHEN – obtain a copy and mutate the holder through the copy
//         List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
//         SaxEvent fromCopy = copy.get(0);
//         MutableHolder holderFromCopy = (MutableHolder) fromCopy.getBody();
//         // mutate via copy
//         holderFromCopy.value = 99;
//         // THEN – the internal list sees the same mutated holder (shallow copy)
//         SaxEvent fromInternal = getInternalList(eventPlayer).get(0);
//         MutableHolder holderFromInternal = (MutableHolder) fromInternal.getBody();
//         assertEquals(99, holderFromInternal.value, "Modifying an element obtained from the copy must affect the internal list element (shallow copy).");
//     }

//     @Test
//     void repeatedCallsReturnDistinctListInstances() {
//         // GIVEN – a non‑empty internal list (already set up)
//         // WHEN – call the method twice
//         List<SaxEvent> firstCopy = eventPlayer.getCopyOfPlayerEventList();
//         List<SaxEvent> secondCopy = eventPlayer.getCopyOfPlayerEventList();
//         // THEN – both copies are different objects
//         assertNotSame(firstCopy, secondCopy, "Each call must return a new List instance");
//         // AND – both contain the same elements in the same order
//         assertEquals(firstCopy, secondCopy, "Both copies must contain identical elements");
//     }

//     @Test
//     void duplicateElementsArePreservedInCopy() {
//         // GIVEN – add the same BodyEvent instance three times
//         BodyEvent dup = new BodyEvent();
//         List<SaxEvent> dupList = new ArrayList<>();
//         dupList.add(dup);
//         dupList.add(dup);
//         dupList.add(dup);
//         setInternalList(eventPlayer, dupList);
//         // WHEN
//         List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
//         // THEN – the copy contains the same number of duplicates in the same order
//         assertEquals(3, copy.size(), "Copy must contain three elements");
//         assertSame(dup, copy.get(0));
//         assertSame(dup, copy.get(1));
//         assertSame(dup, copy.get(2));
//     }

//     @Test
//     void returnedListIsFullyMutable() {
//         List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
//         // add
//         SaxEvent newEvent = new StartEvent();
//         assertDoesNotThrow(() -> copy.add(newEvent), "add() should not throw");
//         // remove
//         assertDoesNotThrow(() -> copy.remove(0), "remove() should not throw");
//         // clear
//         assertDoesNotThrow(copy::clear, "clear() should not throw");
//         assertTrue(copy.isEmpty(), "List should be empty after clear");
//     }

//     @Test
//     void copyRemainsUnchangedAfterInternalClear() throws Exception {
//         // GIVEN – obtain a copy of the current (non‑empty) internal list
//         List<SaxEvent> copy = eventPlayer.getCopyOfPlayerEventList();
//         // WHEN – clear the internal list via reflection
//         getInternalList(eventPlayer).clear();
//         // THEN – the previously obtained copy still holds the original elements
//         assertEquals(3, copy.size(), "Copy must retain its original size after internal list is cleared");
//         assertEquals(0, getInternalList(eventPlayer).size(), "Internal list should be empty after clear");
//     }

//     @Test
//     void nullInternalListThrowsNullPointerException() throws Exception {
//         // GIVEN – force the private field 'saxEvents' to null via reflection
//         setInternalList(eventPlayer, null);
//         // WHEN / THEN – calling the method must throw NPE
//         assertThrows(NullPointerException.class, () -> eventPlayer.getCopyOfPlayerEventList(), "Calling getCopyOfPlayerEventList() when internal list is null must throw NPE");
//     }

    /**
     * Retrieves the private {@code saxEvents} field from the given {@link EventPlayer}
     * instance using reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static List<SaxEvent> getInternalList(EventPlayer player) {
//         try {
//             Field f = EventPlayer.class.getDeclaredField("saxEvents");
//             f.setAccessible(true);
//             return (List<SaxEvent>) f.get(player);
//         } catch (Exception e) {
//             throw new RuntimeException("Unable to access saxEvents field", e);
//         }
//     }
}