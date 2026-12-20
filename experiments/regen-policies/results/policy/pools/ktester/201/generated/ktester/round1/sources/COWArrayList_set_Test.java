package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import java.util.Arrays;
import java.util.List;

class COWArrayList_set_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test interference
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    private static Stream<Arguments> normalReplacementProvider() {
        return Stream.of(// Replace index 0 with "first-replaced"
        Arguments.of(0, "first-replaced", "first"), // Replace index 1 with null (represented as null in Java)
        Arguments.of(1, null, "second"));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// negative index
        Arguments.of(-1, "any"), // index equal to size (size == 2)
        Arguments.of(2, "newElement"), // index greater than size
        Arguments.of(5, "newElement"), // empty list case (size == 0)
        Arguments.of(0, "any"), // extreme index value
        Arguments.of(Integer.MAX_VALUE, "any"));
    }

    @Test
    void setReplacesElementAndReturnsPrevious() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        // when
        Integer previous = (Integer) cowaList.set(1, 20);
        // then
        assertEquals(2, previous, "set should return the element that was previously at the index");
        assertEquals(20, cowaList.get(1), "element at index 1 should be replaced with the new value");
        assertEquals(3, cowaList.size(), "size must stay unchanged after set");
        assertArrayEquals(new Integer[] { 1, 20, 3 }, cowaList.toArray(), "underlying array should reflect the replacement");
    }

    @Test
    void setAtInvalidPositiveIndexThrowsException() {
        // given
        cowaList.add(10);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.set(5, 99), "setting an element beyond the current size must throw IndexOutOfBoundsException");
    }

    @Test
    void setAtNegativeIndexThrowsException() {
        // given
        cowaList.add(10);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.set(-1, 99), "setting an element at a negative index must throw IndexOutOfBoundsException");
    }

    @Test
    void setOnEmptyListThrowsException() {
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.set(0, 42), "setting on an empty list must throw IndexOutOfBoundsException");
    }

    @Test
    void multipleSetOperationsYieldConsistentState() {
        // given
        cowaList.add(5);
        cowaList.add(6);
        // when
        Integer firstPrev = (Integer) cowaList.set(0, 15);
        Integer secondPrev = (Integer) cowaList.set(1, 16);
        // then
        assertEquals(5, firstPrev);
        assertEquals(6, secondPrev);
        assertArrayEquals(new Integer[] { 15, 16 }, cowaList.asTypedArray(), "after successive set calls the list must contain the latest values");
        assertEquals(2, cowaList.size(), "size must remain unchanged after multiple set calls");
    }

    /**
     * Normal replacement scenarios – verifies that the previous element is
     * returned, the list is updated, and the {@code fresh} flag becomes false.
     */
//     @ParameterizedTest(name = "{index} => index={0}, element={1}, expectedPrev={2}")
//     @MethodSource("normalReplacementProvider")
//     void setNormalReplacement(int index, String element, String expectedPrev) {
//         // initialise list with ["first", "second"]
//         cowaList.add("first");
//         cowaList.add("second");
//         // pre‑condition: fresh flag should be false (new list)
//         assertFalse(cowaList.fresh.get(), "fresh flag must start as false");
//         // when
//         Object previous = cowaList.set(index, element);
//         // then
//         assertEquals(expectedPrev, previous, "set should return the previous element");
//         Object[] expected = (index == 0) ? new Object[] { element, "second" } : new Object[] { "first", element };
//         assertArrayEquals(expected, cowaList.asTypedArray(), "list content must reflect the replacement");
//         assertFalse(cowaList.fresh.get(), "fresh flag must be false after a successful set");
//     }

    /**
     * Scenarios that must throw {@link IndexOutOfBoundsException}.
     * The list state must remain unchanged after the exception.
     */
//     @ParameterizedTest(name = "{index} => index={0}, element={1}")
//     @MethodSource("exceptionCasesProvider")
//     void setThrowsIndexOutOfBounds(int index, String element) {
//         // initialise list with ["first", "second"]
//         cowaList.add("first");
//         cowaList.add("second");
//         // capture snapshot before the failing call
//         List<Object> before = Arrays.asList(cowaList.asTypedArray());
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> cowaList.set(index, element), "set should throw IndexOutOfBoundsException for invalid index");
//         // verify list unchanged
//         assertEquals(before, Arrays.asList(cowaList.asTypedArray()), "list must remain unchanged after exception");
//     }
}