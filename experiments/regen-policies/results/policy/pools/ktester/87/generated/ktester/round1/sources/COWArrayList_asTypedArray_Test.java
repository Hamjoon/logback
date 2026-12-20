package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.CopyOnWriteArrayList;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class COWArrayList_asTypedArray_Test {

    /**
     * Model array used only for type information – can be empty.
     */
    private static final Integer[] MODEL = new Integer[0];

    /**
     * Instance under test – created fresh for each test method.
     */
    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a brand‑new list for every test to avoid cross‑test interference.
        list = new COWArrayList<>(MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list – not strictly required but mirrors typical cleanup.
        list.clear();
    }

    @Test
    void asTypedArrayReturnsEmptyArrayWhenListIsEmpty() {
        Integer[] result = list.asTypedArray();
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(0, result.length, "Empty list must yield an empty array");
    }

    @Test
    void asTypedArrayReflectsAddedElementsInCorrectOrder() {
        list.add(10);
        list.add(20);
        list.add(30);
        Integer[] result = list.asTypedArray();
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result, "Array should contain all added elements in insertion order");
    }

    @Test
    void repeatedCallsWithoutModificationReturnSameArrayInstance() {
        list.add(1);
        list.add(2);
        Integer[] first = list.asTypedArray();
        Integer[] second = list.asTypedArray();
        assertSame(first, second, "Consecutive calls without any modification should return the same array instance");
    }

    @Test
    void modificationInvalidatesPreviousArrayInstance() {
        list.add(5);
        Integer[] beforeModification = list.asTypedArray();
        // Trigger a modification
        list.add(15);
        Integer[] afterModification = list.asTypedArray();
        assertNotSame(beforeModification, afterModification, "After a modification the cached array must be refreshed, yielding a new instance");
        assertArrayEquals(new Integer[] { 5, 15 }, afterModification, "The new array must reflect the current list contents");
    }

    @Test
    void asTypedArrayWorksAfterClearOperation() {
        list.add(42);
        list.add(99);
        // Ensure we have a non‑empty snapshot first
        Integer[] populated = list.asTypedArray();
        assertEquals(2, populated.length);
        // Clear the list – this should reset the internal copy
        list.clear();
        Integer[] afterClear = list.asTypedArray();
        assertEquals(0, afterClear.length, "After clearing the list, asTypedArray should return an empty array");
        assertNotSame(populated, afterClear, "Clearing the list must produce a new (empty) array instance");
    }

    /**
     * Test that constructing the list with a {@code null} model array leads to a
     * {@link NullPointerException} when {@code asTypedArray()} is invoked.
     */
    @Test
    void asTypedArrayThrowsNPEWhenModelArrayIsNull() {
        // The constructor accepts a model array; we deliberately pass null.
        COWArrayList<Integer> nullModelList = new COWArrayList<>(null);
        assertThrows(NullPointerException.class, nullModelList::asTypedArray, "Calling asTypedArray() on a list built with a null modelArray should throw NPE");
    }

    /**
     * Test that inserting an element of an incompatible type via reflection
     * (bypassing generic checks) causes {@link ArrayStoreException} when the
     * array is materialised.
     */
    @Test
    void asTypedArrayThrowsArrayStoreExceptionOnTypeMismatch() throws Exception {
        // Create a list whose model type is String.
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        // Use reflection to obtain the private 'underlyingList' field.
        Field underlyingField = COWArrayList.class.getDeclaredField("underlyingList");
        underlyingField.setAccessible(true);
        // The field holds a CopyOnWriteArrayList; we add an Integer via raw access.
        @SuppressWarnings("unchecked")
        CopyOnWriteArrayList rawList = (CopyOnWriteArrayList) underlyingField.get(stringList);
        // raw insertion of an Integer into a List<String>
        rawList.add(123);
        // Now invoking asTypedArray should attempt to copy the raw Integer into a String[].
        assertThrows(ArrayStoreException.class, stringList::asTypedArray, "asTypedArray() should throw ArrayStoreException when the underlying list contains an element of the wrong type");
    }

    /**
     * Test that setting the internal {@code underlyingList} to {@code null}
     * via reflection results in a {@link NullPointerException} when
     * {@code asTypedArray()} is called.
     */
    @Test
    void asTypedArrayThrowsNPEWhenUnderlyingListIsNull() throws Exception {
        // Normal list construction.
        COWArrayList<Integer> normalList = new COWArrayList<>(new Integer[0]);
        // Nullify the private 'underlyingList' field.
        Field underlyingField = COWArrayList.class.getDeclaredField("underlyingList");
        underlyingField.setAccessible(true);
        underlyingField.set(normalList, null);
        // The method should now fail with NPE.
        assertThrows(NullPointerException.class, normalList::asTypedArray, "If underlyingList is null, asTypedArray() should throw NullPointerException");
    }
}