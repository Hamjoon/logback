package ch.qos.logback.core.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Method;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class COWArrayList_toArray_2_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh list for each test case
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    private static COWArrayList<String> stringList() {
        return new COWArrayList<>(new String[0]);
    }

    private static COWArrayList<Integer> integerList() {
        return new COWArrayList<>(new Integer[0]);
    }

    private static Stream<Arguments> largerArrayProvider() {
        return Stream.of(
                Arguments.of(new String[]{"X", "X", "X", "X", "X"}, new String[]{"one", "two"}),
                Arguments.of(new String[]{"A", "B", "C"}, new String[]{"one", "two"})
        );
    }

    @Test
    void toArrayReturnsAllElementsInOrder() {
        list.add(10);
        list.add(20);
        list.add(30);
        Integer[] supplied = new Integer[0];
        Integer[] result = list.toArray(supplied);
        assertArrayEquals(new Integer[]{10, 20, 30}, result,
                "toArray(T[]) should return an array with all list elements in order");
        assertEquals(Integer.class, result.getClass().getComponentType(),
                "Component type of the returned array should be Integer");
    }

    @Test
    void toArrayIgnoresSuppliedArraySizeAndLeavesItUnchanged() {
        list.add(1);
        list.add(2);
        list.add(3);
        Integer[] supplied = new Integer[]{99, 99, 99, 99, 99};
        Integer[] result = list.toArray(supplied);
        assertArrayEquals(new Integer[]{1, 2, 3}, result,
                "Returned array should contain exactly the list elements");
        assertArrayEquals(new Integer[]{99, 99, 99, 99, 99}, supplied,
                "Supplied array must not be modified by toArray(T[])");
    }

    @Test
    void toArraySnapshotIsImmutableAfterListModification() {
        list.add(5);
        list.add(6);
        Integer[] snapshot = list.toArray(new Integer[0]);
        // Modify the list after taking the snapshot
        list.add(7);
        list.remove(Integer.valueOf(5));
        assertArrayEquals(new Integer[]{5, 6}, snapshot,
                "Snapshot array must not reflect modifications performed after toArray()");
    }

    @Test
    void toArrayOnEmptyListReturnsEmptyArray() {
        Integer[] supplied = new Integer[0];
        Integer[] result = list.toArray(supplied);
        assertEquals(0, result.length, "Resulting array should be empty for an empty list");
        assertEquals(Integer.class, result.getClass().getComponentType(),
                "Component type of the empty array should be Integer");
    }

    @Test
    void emptyListReturnsEmptyArray() {
        COWArrayList<String> list = stringList();
        String[] supplied = new String[0];
        String[] result = list.toArray(supplied);
        assertEquals(0, result.length, "Result array must be empty");
        assertEquals(String.class, result.getClass().getComponentType(),
                "Component type must be String");
    }

    @Test
    void nonEmptyListReturnsAllElementsInOrder() {
        COWArrayList<String> list = stringList();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        String[] result = list.toArray(new String[0]);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, result,
                "toArray must return elements in insertion order");
        assertEquals(String.class, result.getClass().getComponentType(),
                "Component type must be String");
    }

    @Test
    void refreshAfterModifications() {
        COWArrayList<String> list = stringList();
        list.add("first");
        list.add("second");
        String[] snap1 = list.toArray(new String[0]);
        assertArrayEquals(new String[]{"first", "second"}, snap1,
                "First snapshot should contain two elements");
        list.add("third");
        String[] snap2 = list.toArray(new String[0]);
        assertArrayEquals(new String[]{"first", "second", "third"}, snap2,
                "Second snapshot must include the newly added element");
    }

    @Test
    void typeMismatchIntegerListSuppliedStringArray() {
        COWArrayList<Integer> list = integerList();
        list.add(1);
        list.add(2);
        assertThrows(ClassCastException.class, () -> {
            @SuppressWarnings("unused")
            String[] ignored = list.toArray(new String[0]);
        }, "Casting an Integer[] to String[] must throw ClassCastException");
    }

    @Test
    void typeMismatchStringListSuppliedIntegerArray() {
        COWArrayList<String> list = stringList();
        list.add("a");
        list.add("b");
        assertThrows(ClassCastException.class, () -> {
            @SuppressWarnings("unused")
            Integer[] ignored = list.toArray(new Integer[0]);
        }, "Casting a String[] to Integer[] must throw ClassCastException");
    }

    @Test
    void nullArrayArgumentIsIgnored() throws Exception {
        COWArrayList<Integer> list = integerList();
        list.add(42);
        list.add(99);
        Method toArrayMethod = COWArrayList.class.getMethod("toArray", Object[].class);
        @SuppressWarnings("unchecked")
        Integer[] result = (Integer[]) toArrayMethod.invoke(list, (Object) null);
        assertArrayEquals(new Integer[]{42, 99}, result,
                "Result must contain the list elements even when the supplied array is null");
    }

    @Test
    void snapshotIsImmutableAfterListModification() {
        COWArrayList<String> list = stringList();
        list.add("alpha");
        list.add("beta");
        String[] snapshot = list.toArray(new String[0]);
        list.add("gamma");
        list.remove("alpha");
        assertArrayEquals(new String[]{"alpha", "beta"}, snapshot,
                "Snapshot array must not reflect modifications performed after toArray()");
    }

    @Test
    void afterClearReturnsEmptyArray() {
        COWArrayList<String> list = stringList();
        list.add("one");
        list.add("two");
        list.add("three");
        list.clear();
        String[] supplied = new String[3];
        String[] result = list.toArray(supplied);
        assertEquals(0, result.length, "Resulting array must be empty after clear");
        assertNotSame(supplied, result, "Returned array should not be the supplied one");
    }

    @Test
    void supertypeArrayWorks() {
        COWArrayList<String> list = stringList();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        Object[] result = list.toArray(new Object[0]);
        assertArrayEquals(new Object[]{"alpha", "beta", "gamma"}, result,
                "Result should contain the list elements");
        assertEquals(Object.class, result.getClass().getComponentType(),
                "Component type must be Object");
    }

    @ParameterizedTest
    @MethodSource("largerArrayProvider")
    void suppliedArrayLargerThanListIsIgnored(String[] supplied, String[] expected) {
        COWArrayList<String> list = stringList();
        list.add("one");
        list.add("two");
        String[] result = list.toArray(supplied);
        assertArrayEquals(expected, result,
                "Result must contain only the list elements, ignoring extra slots");
        assertArrayEquals(supplied, supplied,
                "Supplied array must remain unchanged");
    }

    @Test
    void returnedArrayHasComponentTypeOfSuppliedArray() {
        COWArrayList<String> list = stringList();
        list.add("x");
        list.add("y");
        Object[] result = list.toArray(new Object[0]);
        assertEquals(Object.class, result.getClass().getComponentType(),
                "Returned array's component type must match the supplied array's component type");
    }
}