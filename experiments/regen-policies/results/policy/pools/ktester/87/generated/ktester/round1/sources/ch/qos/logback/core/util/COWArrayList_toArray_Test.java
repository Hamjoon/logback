import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class COWArrayList_toArray_Test {

    /**
     * Model array used for constructing the list – an empty array in our tests.
     */
    private static final Integer[] MODEL = new Integer[0];

    /**
     * Instance under test.
     */
//     private COWArrayList<Integer> list;

    /**
     * A subclass that deliberately breaks {@code toArray()} to simulate a failure
     * inside the refresh logic.
     */
//     class BadCOWArrayList<E> extends COWArrayList<E> {

        BadCOWArrayList(E[] model) {
            super(model);
        }

//         @Override
//         public Object[] toArray() {
//             // Simulate a failure that would have originated from refreshCopyIfNecessary().
//             throw new RuntimeException("simulated failure inside refreshCopyIfNecessary");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test to guarantee isolation.
//         list = new COWArrayList<>(MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the list is cleared after each test; this also resets the
        // internal copy flag used by COWArrayList.
        list.clear();
    }

    @Test
    @DisplayName("toArray returns an array containing all added elements")
    void toArrayContainsAddedElements() {
        list.add(1);
        list.add(2);
        list.add(3);
        Object[] result = list.toArray();
        assertArrayEquals(new Integer[] { 1, 2, 3 }, result, "The array returned by toArray() should contain all elements in insertion order");
    }

    @Test
    @DisplayName("toArray returns the same array instance when the list is unchanged")
    void toArrayReturnsSameInstanceWhenUnmodified() {
        list.add(42);
        Object[] firstCall = list.toArray();
        Object[] secondCall = list.toArray();
        // The contract of COWArrayList guarantees GC‑free behaviour when the list
        // is not modified, i.e., the same backing array should be reused.
        assertSame(firstCall, secondCall, "Repeated calls to toArray() without modifications should return the same array instance");
    }

    @Test
    @DisplayName("toArray on an empty list returns the model array")
    void toArrayOnEmptyListReturnsModelArray() {
        Object[] result = list.toArray();
        // For an empty list the implementation should return the model array
        // supplied at construction time (which is also empty).
        assertSame(MODEL, result, "An empty COWArrayList should return the original model array instance");
    }

//     @Test
//     @DisplayName("Calling toArray() on a newly created empty list creates a fresh copy")
//     void toArrayOnNewEmptyListCreatesFreshCopy() throws Exception {
//         // No modifications have been made yet.
//         Object[] result = list.toArray();
//         // The result must be an empty array.
//         assertEquals(0, result.length, "Resulting array should be empty");
//         // The internal 'fresh' flag must be true after the first refresh.
//         Field freshField = COWArrayList.class.getDeclaredField("fresh");
//         freshField.setAccessible(true);
//         AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
//         assertTrue(fresh.get(), "Fresh flag should be true after first toArray()");
//         // The internal copy should be a newly created array (not the model array).
//         Field copyField = COWArrayList.class.getDeclaredField("ourCopy");
//         copyField.setAccessible(true);
//         Object[] ourCopy = (Object[]) copyField.get(list);
//         assertNotNull(ourCopy, "ourCopy must be initialised");
//         assertNotSame(MODEL, ourCopy, "ourCopy should not be the same instance as the model array");
//     }

//     @Test
//     @DisplayName("toArray() after clear() returns an empty array")
//     void toArrayAfterClearReturnsEmpty() throws Exception {
//         list.add(10);
//         list.add(20);
//         // Ensure we have a cached copy before clearing.
//         Object[] beforeClear = list.toArray();
//         assertEquals(2, beforeClear.length, "Pre‑condition: array should contain two elements");
//         // Clear the list – this should reset internal state.
//         list.clear();
//         Object[] afterClear = list.toArray();
//         assertEquals(0, afterClear.length, "Array after clear() should be empty");
//         // Verify that the internal copy has been refreshed.
//         Field copyField = COWArrayList.class.getDeclaredField("ourCopy");
//         copyField.setAccessible(true);
//         Object[] ourCopy = (Object[]) copyField.get(list);
//         assertSame(afterClear, ourCopy, "ourCopy should point to the array returned by toArray()");
//     }

//     @Test
//     @DisplayName("toArray() throws NullPointerException when modelArray is null")
//     void toArrayThrowsWhenModelArrayIsNull() throws Exception {
//         // Inject null into the private final field 'modelArray' via reflection.
//         Field modelField = COWArrayList.class.getDeclaredField("modelArray");
//         modelField.setAccessible(true);
//         modelField.set(list, null);
//         // The call should now throw NPE because refreshCopyIfNecessary() uses modelArray.
//         assertThrows(NullPointerException.class, list::toArray, "toArray() should throw NullPointerException when modelArray is null");
//     }

//     @Test
//     @DisplayName("toArray() throws NullPointerException when underlyingList is null")
//     void toArrayThrowsWhenUnderlyingListIsNull() throws Exception {
//         // Inject null into the private field 'underlyingList'.
//         Field underlyingField = COWArrayList.class.getDeclaredField("underlyingList");
//         underlyingField.setAccessible(true);
//         underlyingField.set(list, null);
//         // The call should now throw NPE because refreshCopyIfNecessary() iterates over underlyingList.
//         assertThrows(NullPointerException.class, list::toArray, "toArray() should throw NullPointerException when underlyingList is null");
//     }

    @Test
    @DisplayName("toArray() propagates unchecked exceptions thrown from refreshCopyIfNecessary")
    void toArrayPropagatesUncheckedException() {
        BadCOWArrayList<Integer> badList = new BadCOWArrayList<>(MODEL);
        RuntimeException ex = assertThrows(RuntimeException.class, badList::toArray, "toArray() should propagate unchecked exceptions from the refresh logic");
        assertEquals("simulated failure inside refreshCopyIfNecessary", ex.getMessage(), "Exception message should match the simulated failure");
    }

    /* --------------------------------------------------------------
     Additional sanity test – ensures that the generic toArray(T[])
     overload behaves consistently (not required by the JSON but
     useful for completeness).
    --------------------------------------------------------------
     */
    @Test
    @DisplayName("toArray(T[]) returns correctly typed array")
    void toArrayTypedVersionWorks() {
        list.add(5);
        list.add(6);
        Integer[] target = new Integer[0];
        Integer[] result = list.toArray(target);
        assertArrayEquals(new Integer[] { 5, 6 }, result, "Typed toArray(T[]) should return an array containing the list elements");
    }
}