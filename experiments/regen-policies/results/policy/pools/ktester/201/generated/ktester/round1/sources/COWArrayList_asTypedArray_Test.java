package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class COWArrayList_asTypedArray_Test {

    // Model array used for construction – can be empty or pre‑sized.
    private Integer[] model;

    // Instance under test.
    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh list to avoid cross‑test interference.
        model = new Integer[0];
        list = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps GC and makes the test class tidy.
        list = null;
        model = null;
    }

    /**
     * Sets a private field on the {@link COWArrayList} instance via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = COWArrayList.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // possible future extensions.
    private static Stream<Arguments> emptyListScenarios() {
        return Stream.of(// pre‑sized but still empty
        Arguments.of(new Integer[0]), Arguments.of(new Integer[5]));
    }

    /**
     * When the list is empty, {@code asTypedArray()} should return an empty array
     * that matches the model's component type.
     */
    @Test
    void asTypedArrayReturnsEmptyArrayWhenListIsEmpty() {
        Integer[] result = list.asTypedArray();
        assertArrayEquals(new Integer[0], result, "asTypedArray should return an empty array for an empty list");
    }

    /**
     * After adding elements, {@code asTypedArray()} must contain those elements
     * in insertion order.
     */
    @Test
    void asTypedArrayContainsAddedElements() {
        list.add(10);
        list.add(20);
        list.add(30);
        Integer[] result = list.asTypedArray();
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result, "asTypedArray should reflect the current list contents");
    }

    /**
     * Repeated calls without any modification must return the same array
     * instance – this is the GC‑free guarantee.
     */
    @Test
    void asTypedArrayReturnsSameInstanceWhenUnmodified() {
        list.add(1);
        Integer[] first = list.asTypedArray();
        Integer[] second = list.asTypedArray();
        assertSame(first, second, "Repeated asTypedArray calls on an unmodified list should return the same array instance");
    }

    /**
     * After a modification the previously obtained array must be discarded and a
     * new one created.
     */
    @Test
    void asTypedArrayCreatesNewInstanceAfterModification() {
        list.add(1);
        Integer[] before = list.asTypedArray();
        // Mutate the list – this should trigger a refresh of the cached copy.
        list.add(2);
        Integer[] after = list.asTypedArray();
        assertNotSame(before, after, "asTypedArray should return a new array instance after the list is modified");
        assertArrayEquals(new Integer[] { 1, 2 }, after, "The new array must contain the updated list contents");
    }

    /**
     * Verify that the array returned is of the same runtime type as the model
     * array supplied to the constructor.
     */
    @Test
    void asTypedArrayHasSameComponentTypeAsModelArray() {
        list.add(42);
        Integer[] result = list.asTypedArray();
        // The component type of the returned array should be Integer (same as model).
        assertEquals(Integer.class, result.getClass().getComponentType(), "Component type of the returned array should match the model array's component type");
    }

    /**
     * Reads a private field from the {@link COWArrayList} instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) {
        try {
            Field f = COWArrayList.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Fresh flag false – empty list.
     * Expect an empty array, `ourCopy` set, and `fresh` stays false.
     */
    @Test
    void freshFlagFalseEmptyList() {
        // Preconditions
        assertFalse((Boolean) getPrivateField(list, "fresh"), "fresh should initially be false");
        Integer[] result = list.asTypedArray();
        // Verify result
        assertArrayEquals(new Integer[0], result);
        // Verify internal state
        assertSame(result, getPrivateField(list, "ourCopy"), "ourCopy should reference the returned array");
        assertFalse((Boolean) getPrivateField(list, "fresh"), "fresh must remain false after returning empty array");
    }

    /**
     * Fresh flag true – after adding an element.
     */
    @Test
    void freshFlagTrueAfterAdd() {
        // add sets fresh = true internally
        list.add(99);
        // Ensure fresh is true before asTypedArray()
        assertTrue((Boolean) getPrivateField(list, "fresh"), "fresh should be true after add");
        Integer[] result = list.asTypedArray();
        // Validate array content
        assertArrayEquals(new Integer[] { 99 }, result);
        // fresh must be reset
        assertFalse((Boolean) getPrivateField(list, "fresh"), "fresh must be false after refresh");
        // ourCopy must hold the new array
        assertSame(result, getPrivateField(list, "ourCopy"));
    }

    /**
     * No refresh needed – subsequent call returns same instance.
     */
    @Test
    void subsequentCallReturnsSameInstanceWhenUnmodified() {
        list.add(5);
        Integer[] first = list.asTypedArray();
        // fresh is now false
        assertFalse((Boolean) getPrivateField(list, "fresh"));
        Integer[] second = list.asTypedArray();
        assertSame(first, second, "Second call without modification must return same array instance");
    }

    /**
     * Multiple modifications between calls.
     */
    @Test
    void multipleModificationsProduceCorrectArray() {
        list.add(1);
        list.add(2);
        list.add(3);
        Integer[] afterAdds = list.asTypedArray();
        assertArrayEquals(new Integer[] { 1, 2, 3 }, afterAdds);
        // Remove one element
        list.remove(Integer.valueOf(2));
        Integer[] afterRemove = list.asTypedArray();
        assertArrayEquals(new Integer[] { 1, 3 }, afterRemove);
        assertNotSame(afterAdds, afterRemove, "Array instance must change after modification");
        // AddIfAbsent (adds because 4 is absent)
        list.addIfAbsent(4);
        Integer[] afterAddIfAbsent = list.asTypedArray();
        assertArrayEquals(new Integer[] { 1, 3, 4 }, afterAddIfAbsent);
    }

    /**
     * Refresh when underlying list is cleared.
     */
    @Test
    void clearTriggersRefresh() {
        list.add(10);
        list.add(20);
        Integer[] beforeClear = list.asTypedArray();
        assertArrayEquals(new Integer[] { 10, 20 }, beforeClear);
        // should set fresh = true
        list.clear();
        assertTrue((Boolean) getPrivateField(list, "fresh"), "fresh should be true after clear");
        Integer[] afterClear = list.asTypedArray();
        assertArrayEquals(new Integer[0], afterClear);
        assertFalse((Boolean) getPrivateField(list, "fresh"), "fresh reset after refresh");
        assertNotSame(beforeClear, afterClear, "Array instance must change after clear");
    }

    /**
     * Add null element – handling of nulls.
     */
    @Test
    void addNullElement() {
        list.add(null);
        assertTrue((Boolean) getPrivateField(list, "fresh"), "fresh true after adding null");
        Integer[] result = list.asTypedArray();
        assertEquals(1, result.length);
        assertNull(result[0], "Array element should be null");
        assertFalse((Boolean) getPrivateField(list, "fresh"), "fresh reset after refresh");
    }

    /**
     * addIfAbsent prevents duplicate – array reflects single instance.
     */
    @Test
    void addIfAbsentPreventsDuplicate() {
        list.addIfAbsent(7);
        // second call should not modify list
        list.addIfAbsent(7);
        // First asTypedArray triggers refresh
        Integer[] first = list.asTypedArray();
        assertArrayEquals(new Integer[] { 7 }, first);
        // fresh is now false
        assertFalse((Boolean) getPrivateField(list, "fresh"));
        // Second call without modification should return same instance
        Integer[] second = list.asTypedArray();
        assertSame(first, second, "Duplicate addIfAbsent must not cause a refresh");
    }

    /**
     * remove non‑existent element – no refresh, same array instance.
     */
    @Test
    void removeNonExistentDoesNotRefresh() {
        list.add(1);
        list.add(2);
        Integer[] cached = list.asTypedArray();
        // remove an element that is not present
        boolean removed = list.remove(Integer.valueOf(99));
        assertFalse(removed, "remove should return false for non‑existent element");
        // fresh must stay false
        assertFalse((Boolean) getPrivateField(list, "fresh"));
        Integer[] after = list.asTypedArray();
        assertSame(cached, after, "Array instance must stay the same when removal does nothing");
    }

    /**
     * addAll with collection – array reflects all added elements.
     */
    @Test
    void addAllReflectsCollection() {
        Collection<String> coll = Arrays.asList("a", "b", "c");
        // Need a COWArrayList<String> for this test
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        stringList.addAll(coll);
        assertTrue((Boolean) getPrivateField(stringList, "fresh"), "fresh true after addAll");
        String[] result = stringList.asTypedArray();
        assertArrayEquals(new String[] { "a", "b", "c" }, result);
        assertFalse((Boolean) getPrivateField(stringList, "fresh"), "fresh reset after refresh");
    }

    /**
     * Consecutive calls after clear – same empty array instance.
     */
    @Test
    void consecutiveCallsAfterClearReturnSameEmptyInstance() {
        list.add(5);
        list.add(6);
        Integer[] nonEmpty = list.asTypedArray();
        assertEquals(2, nonEmpty.length);
        // marks stale
        list.clear();
        Integer[] firstEmpty = list.asTypedArray();
        assertEquals(0, firstEmpty.length);
        assertFalse((Boolean) getPrivateField(list, "fresh"));
        Integer[] secondEmpty = list.asTypedArray();
        assertSame(firstEmpty, secondEmpty, "Two consecutive calls after clear must return same empty array");
    }

    /**
     * Returned array type matches model type.
     */
    @Test
    void returnedArrayMatchesModelType() {
        list.add(1);
        list.add(2);
        Integer[] result = list.asTypedArray();
        assertEquals(Integer[].class, result.getClass(), "Returned array class must be exactly the model array class");
    }

    /**
     * Modifying returned array does not affect list.
     */
    @Test
    void modifyingReturnedArrayDoesNotAffectList() {
        list.add(100);
        list.add(200);
        Integer[] first = list.asTypedArray();
        // Mutate the returned array
        first[0] = 999;
        // Obtain a fresh copy again
        Integer[] second = list.asTypedArray();
        // The list's data must remain unchanged
        assertArrayEquals(new Integer[] { 100, 200 }, second, "Changes to the previously returned array must not affect the list");
    }

    /**
     * modelArray null – NullPointerException.
     *
     * The public constructor does not allow a null model array, so we create a
     * valid instance and then set the private {@code modelArray} field to {@code null}
     * via reflection.
     */
    @Test
    void nullModelArrayThrowsNPE() throws Exception {
        // Create a normal list first
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        // Force modelArray to null
        setPrivateField(stringList, "modelArray", null);
        // Expect NPE when asTypedArray tries to allocate a new array based on the null model
        assertThrows(NullPointerException.class, stringList::asTypedArray, "asTypedArray should throw NPE when modelArray is null");
    }

    @ParameterizedTest
    @MethodSource("emptyListScenarios")
    void asTypedArrayOnVariousEmptyModels(Integer[] customModel) {
        COWArrayList<Integer> customList = new COWArrayList<>(customModel);
        Integer[] result = customList.asTypedArray();
        assertEquals(0, result.length);
        assertEquals(customModel.getClass().getComponentType(), result.getClass().getComponentType(), "Component type must match the supplied model array");
    }
}
