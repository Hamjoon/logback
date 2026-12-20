package ch.qos.logback.core.util;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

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

    // -----------------------------------------------------------------------
    // Parameter source for the parametrized test
    // -----------------------------------------------------------------------
    private static Stream<Arguments> emptyListScenarios() {
        // pre‑sized but still empty
        return Stream.of(
                Arguments.of(new Integer[0]),
                Arguments.of(new Integer[5])
        );
    }

    // -----------------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------------

    @Test
    void asTypedArrayReturnsEmptyArrayWhenListIsEmpty() {
        Integer[] result = list.asTypedArray();
        assertArrayEquals(new Integer[0], result,
                "asTypedArray should return an empty array for an empty list");
    }

    @Test
    void asTypedArrayContainsAddedElements() {
        list.add(10);
        list.add(20);
        list.add(30);
        Integer[] result = list.asTypedArray();
        assertArrayEquals(new Integer[]{10, 20, 30}, result,
                "asTypedArray should reflect the current list contents");
    }

    @Test
    void asTypedArrayReturnsSameInstanceWhenUnmodified() {
        list.add(1);
        Integer[] first = list.asTypedArray();
        Integer[] second = list.asTypedArray();
        assertSame(first, second,
                "Repeated asTypedArray calls on an unmodified list should return the same array instance");
    }

    @Test
    void asTypedArrayCreatesNewInstanceAfterModification() {
        list.add(1);
        Integer[] before = list.asTypedArray();
        list.add(2); // mutation
        Integer[] after = list.asTypedArray();
        assertNotSame(before, after,
                "asTypedArray should return a new array instance after the list is modified");
        assertArrayEquals(new Integer[]{1, 2}, after,
                "The new array must contain the updated list contents");
    }

    @Test
    void asTypedArrayHasSameComponentTypeAsModelArray() {
        list.add(42);
        Integer[] result = list.asTypedArray();
        assertEquals(Integer.class, result.getClass().getComponentType(),
                "Component type of the returned array should match the model array's component type");
    }

    @Test
    void freshFlagFalseEmptyList() {
        assertFalse(getPrivateField(list, "fresh"),
                "fresh should initially be false");
        Integer[] result = list.asTypedArray();
        assertArrayEquals(new Integer[0], result);
        assertSame(result, getPrivateField(list, "ourCopy"),
                "ourCopy should reference the returned array");
        assertFalse(getPrivateField(list, "fresh"),
                "fresh must remain false after returning empty array");
    }

    @Test
    void freshFlagTrueAfterAdd() {
        list.add(99);
        assertTrue(getPrivateField(list, "fresh"),
                "fresh should be true after add");
        Integer[] result = list.asTypedArray();
        assertArrayEquals(new Integer[]{99}, result);
        assertFalse(getPrivateField(list, "fresh"),
                "fresh must be false after refresh");
        assertSame(result, getPrivateField(list, "ourCopy"));
    }

    @Test
    void subsequentCallReturnsSameInstanceWhenUnmodified() {
        list.add(5);
        Integer[] first = list.asTypedArray();
        assertFalse(getPrivateField(list, "fresh"));
        Integer[] second = list.asTypedArray();
        assertSame(first, second,
                "Second call without modification must return same array instance");
    }

    @Test
    void multipleModificationsProduceCorrectArray() {
        list.add(1);
        list.add(2);
        list.add(3);
        Integer[] afterAdds = list.asTypedArray();
        assertArrayEquals(new Integer[]{1, 2, 3}, afterAdds);

        list.remove(Integer.valueOf(2));
        Integer[] afterRemove = list.asTypedArray();
        assertArrayEquals(new Integer[]{1, 3}, afterRemove);
        assertNotSame(afterAdds, afterRemove,
                "Array instance must change after modification");

        list.addIfAbsent(4);
        Integer[] afterAddIfAbsent = list.asTypedArray();
        assertArrayEquals(new Integer[]{1, 3, 4}, afterAddIfAbsent);
    }

    @Test
    void clearTriggersRefresh() {
        list.add(10);
        list.add(20);
        Integer[] beforeClear = list.asTypedArray();
        assertArrayEquals(new Integer[]{10, 20}, beforeClear);

        list.clear();
        assertTrue(getPrivateField(list, "fresh"),
                "fresh should be true after clear");

        Integer[] afterClear = list.asTypedArray();
        assertArrayEquals(new Integer[0], afterClear);
        assertFalse(getPrivateField(list, "fresh"),
                "fresh reset after refresh");
        assertNotSame(beforeClear, afterClear,
                "Array instance must change after clear");
    }

    @Test
    void addNullElement() {
        list.add(null);
        assertTrue(getPrivateField(list, "fresh"),
                "fresh true after adding null");
        Integer[] result = list.asTypedArray();
        assertEquals(1, result.length);
        assertNull(result[0], "Array element should be null");
        assertFalse(getPrivateField(list, "fresh"),
                "fresh reset after refresh");
    }

    @Test
    void addIfAbsentPreventsDuplicate() {
        list.addIfAbsent(7);
        list.addIfAbsent(7); // second call does not modify
        Integer[] first = list.asTypedArray();
        assertArrayEquals(new Integer[]{7}, first);
        assertFalse(getPrivateField(list, "fresh"));

        Integer[] second = list.asTypedArray();
        assertSame(first, second,
                "Duplicate addIfAbsent must not cause a refresh");
    }

    @Test
    void removeNonExistentDoesNotRefresh() {
        list.add(1);
        list.add(2);
        Integer[] cached = list.asTypedArray();

        boolean removed = list.remove(Integer.valueOf(99));
        assertFalse(removed, "remove should return false for non‑existent element");
        assertFalse(getPrivateField(list, "fresh"));

        Integer[] after = list.asTypedArray();
        assertSame(cached, after,
                "Array instance must stay the same when removal does nothing");
    }

    @Test
    void addAllReflectsCollection() {
        Collection<String> coll = Arrays.asList("a", "b", "c");
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        stringList.addAll(coll);
        assertTrue(getPrivateField(stringList, "fresh"),
                "fresh true after addAll");
        String[] result = stringList.asTypedArray();
        assertArrayEquals(new String[]{"a", "b", "c"}, result);
        assertFalse(getPrivateField(stringList, "fresh"),
                "fresh reset after refresh");
    }

    @Test
    void consecutiveCallsAfterClearReturnSameEmptyInstance() {
        list.add(5);
        list.add(6);
        Integer[] nonEmpty = list.asTypedArray();
        assertEquals(2, nonEmpty.length);

        list.clear();
        Integer[] firstEmpty = list.asTypedArray();
        assertEquals(0, firstEmpty.length);
        assertFalse(getPrivateField(list, "fresh"));

        Integer[] secondEmpty = list.asTypedArray();
        assertSame(firstEmpty, secondEmpty,
                "Two consecutive calls after clear must return same empty array");
    }

    @Test
    void returnedArrayMatchesModelType() {
        list.add(1);
        list.add(2);
        Integer[] result = list.asTypedArray();
        assertEquals(Integer[].class, result.getClass(),
                "Returned array class must be exactly the model array class");
    }

    @Test
    void modifyingReturnedArrayDoesNotAffectList() {
        list.add(100);
        list.add(200);
        Integer[] first = list.asTypedArray();
        first[0] = 999; // mutate the returned array
        Integer[] second = list.asTypedArray();
        assertArrayEquals(new Integer[]{100, 200}, second,
                "Changes to the previously returned array must not affect the list");
    }

    @Test
    void nullModelArrayThrowsNPE() throws Exception {
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        setPrivateField(stringList, "modelArray", null);
        assertThrows(NullPointerException.class, stringList::asTypedArray,
                "asTypedArray should throw NPE when modelArray is null");
    }

    @ParameterizedTest
    @MethodSource("emptyListScenarios")
    void asTypedArrayOnVariousEmptyModels(Integer[] customModel) {
        COWArrayList<Integer> customList = new COWArrayList<>(customModel);
        Integer[] result = customList.asTypedArray();
        assertEquals(0, result.length);
        assertEquals(customModel.getClass().getComponentType(),
                result.getClass().getComponentType(),
                "Component type must match the supplied model array");
    }
}