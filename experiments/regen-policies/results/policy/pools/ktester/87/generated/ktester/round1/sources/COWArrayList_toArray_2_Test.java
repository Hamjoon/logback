package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_toArray_2_Test {

    /**
     * Model array passed to the constructor – can be empty or pre‑sized.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> list;

    /**
     * Model array passed to the constructor – can be empty or pre‑sized.
     */
    private Integer[] intModel;

    /**
     * Instance under test for Integer elements.
     */
    private COWArrayList<Integer> intList;

    /**
     * Instance under test for String elements.
     */
    private COWArrayList<String> stringList;

    @BeforeEach
    void setupBeforeEach() {
        // start each test with fresh empty lists
        intModel = new Integer[0];
        intList = new COWArrayList<>(intModel);
        stringList = new COWArrayList<>(new String[0]);
        // initialise the generic list used in the incompatible‑type test
        list = new COWArrayList<>(new Integer[0]);
    }

    /**
     * Provides a matrix of inputs and expected outputs for the basic behaviour
     * scenarios described in the JSON test specification.
     */
    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// empty list → empty Object[]
        Arguments.of(new Object[0], new Object[0]), // two strings, zero‑length String[]
        Arguments.of(new String[0], new String[] { "alpha", "beta" }), // two strings, oversized String[5]
        Arguments.of(new String[5], new String[] { "alpha", "beta" }), // three integers, zero‑length Integer[]
        Arguments.of(new Integer[0], new Integer[] { 1, 2, 3 }), // list of Integer, request Number[] (covariant)
        Arguments.of(new Number[0], new Integer[] { 1, 2 }), // list of String, request Object[] (String[] is assignable to Object[])
        Arguments.of(new Object[0], new String[] { "alpha", "beta" }));
    }

    /**
     * Verify that an empty {@code COWArrayList} returns an empty array
     * regardless of the supplied destination array.
     */
    @Test
    void toArrayOnEmptyListReturnsEmptyArray() {
        // larger than needed
        Integer[] destination = new Integer[5];
        Integer[] result = intList.toArray(destination);
        assertArrayEquals(new Integer[0], result, "Empty list should produce an empty array");
        // The returned array should NOT be the same instance as the supplied one
        assertNotSame(destination, result, "Returned array must be a freshly created copy");
    }

    /**
     * When the list contains elements, {@code toArray(T[])} must return an
     * array containing exactly those elements – the size of the supplied
     * array is irrelevant.
     */
    @Test
    void toArrayWithElementsIgnoresSuppliedArraySize() {
        intList.add(10);
        intList.add(20);
        intList.add(30);
        // Supply an array that is larger than the list size
        Integer[] oversized = new Integer[10];
        Integer[] result = intList.toArray(oversized);
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result, "Returned array must contain the list elements in order");
        // The returned array should be a new array, not the one we passed in
        assertNotSame(oversized, result);
        // Its length must match the list size, not the supplied array length
        assertEquals(3, result.length);
    }

    /**
     * Ensure that the snapshot returned by {@code toArray(T[])} is immutable
     * with respect to subsequent modifications of the list.
     */
    @Test
    void toArraySnapshotIsIndependentFromLaterModifications() {
        intList.add(1);
        intList.add(2);
        Integer[] snapshot = intList.toArray(new Integer[0]);
        // modify the list after taking the snapshot
        intList.add(3);
        intList.remove(Integer.valueOf(1));
        // snapshot must remain unchanged
        assertArrayEquals(new Integer[] { 1, 2 }, snapshot, "Snapshot must not reflect modifications performed after the call");
    }

    /**
     * Passing an array of an incompatible component type should result in a
     * {@link ClassCastException} because the implementation casts the internal
     * array to the generic type {@code T[]}.
     */
    @Test
    void toArrayWithIncompatibleArrayTypeThrowsClassCastException() {
        // use the correctly initialised list
        list.add(42);
        String[] stringArray = new String[0];
        assertThrows(ClassCastException.class, () -> {
            // This cast is performed inside the method implementation
            list.toArray(stringArray);
        });
    }

    /**
     * Verify that the method works correctly when the supplied array has the
     * exact size of the list – the implementation still returns its own copy,
     * not the supplied array.
     */
    @Test
    void toArrayExactSizeArrayReturnedIsCopy() {
        intList.add(7);
        intList.add(8);
        Integer[] exactSize = new Integer[2];
        Integer[] result = intList.toArray(exactSize);
        assertArrayEquals(new Integer[] { 7, 8 }, result);
        assertNotSame(exactSize, result, "Even when sizes match, a new array should be returned");
    }

    @ParameterizedTest(name = "toArray with supplied array of type {0.getClass().getSimpleName()}")
    @MethodSource("basicBehaviorProvider")
    void toArrayBasicBehavior(Object suppliedArray, Object expectedArray) {
        // Determine which list instance to use based on the expected component type
        if (expectedArray instanceof String[]) {
            // ---- String scenario -------------------------------------------------
            stringList.add("alpha");
            stringList.add("beta");
            String[] result = stringList.toArray((String[]) suppliedArray);
            assertArrayEquals((String[]) expectedArray, result);
            assertNotSame(suppliedArray, result, "Returned array must be a fresh copy");
            // length must equal number of elements, not the supplied array length
            assertEquals(((String[]) expectedArray).length, result.length);
        } else if (expectedArray instanceof Integer[]) {
            // ---- Integer scenario -----------------------------------------------
            intList.add(1);
            intList.add(2);
            // For the mutation case we need a third element before the second call
            if (((Integer[]) expectedArray).length == 3) {
                intList.add(3);
            }
            Integer[] result = intList.toArray((Integer[]) suppliedArray);
            assertArrayEquals((Integer[]) expectedArray, result);
            assertNotSame(suppliedArray, result);
        } else if (expectedArray instanceof Number[]) {
            // ---- Number (super‑type) scenario ------------------------------------
            intList.add(1);
            intList.add(2);
            Number[] result = intList.toArray((Number[]) suppliedArray);
            assertArrayEquals((Number[]) expectedArray, result);
            assertNotSame(suppliedArray, result);
        } else if (expectedArray instanceof Object[]) {
            // ---- Object[] with String elements ------------------------------------
            stringList.add("alpha");
            stringList.add("beta");
            Object[] result = stringList.toArray((Object[]) suppliedArray);
            // The runtime type of the returned array is actually String[]
            assertArrayEquals((Object[]) expectedArray, result);
            assertNotSame(suppliedArray, result);
        } else {
            fail("Unsupported test data type");
        }
    }

    @Test
    void toArrayWithNullArgumentThrowsNullPointerException() {
        intList.add(1);
        // Cast null to the array overload to avoid the overload ambiguity
        assertThrows(NullPointerException.class, () -> intList.toArray((Integer[]) null));
    }

    @Test
    void toArrayPreservesNullElements() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add(null);
        list.add("test");
        String[] result = list.toArray(new String[0]);
        assertArrayEquals(new String[] { null, "test" }, result, "The returned array must preserve null entries in their original positions");
    }

    @Test
    void toArrayMultipleSuccessiveCallsWithoutMutationReturnSameReference() {
        stringList.add("x");
        stringList.add("y");
        stringList.add("z");
        String[] first = stringList.toArray(new String[0]);
        String[] second = stringList.toArray(new String[0]);
        // According to the implementation, the internal copy is cached and
        // should be returned unchanged when the list has not been modified.
        assertSame(first, second, "Consecutive toArray calls without mutation should return the same array instance");
    }

    @Test
    void toArrayAfterMutationCreatesNewCopy() {
        stringList.add("a");
        stringList.add("b");
        String[] first = stringList.toArray(new String[0]);
        // mutate the list – this must invalidate the cached copy
        stringList.add("c");
        String[] second = stringList.toArray(new String[0]);
        assertNotSame(first, second, "A mutation must cause toArray to produce a new array instance");
        assertArrayEquals(new String[] { "a", "b", "c" }, second);
    }
}
