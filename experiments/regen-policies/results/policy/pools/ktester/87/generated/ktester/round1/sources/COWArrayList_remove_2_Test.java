package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_remove_2_Test {

    /**
     * Model array required by the constructor – can be empty.
     */
    private static final Integer[] EMPTY_MODEL = new Integer[0];

    /**
     * Instance under test, created fresh for each test method.
     */
    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new list for every test to guarantee isolation.
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        cowaList = null;
    }

    /**
     * Provides successful removal scenarios.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>initial list contents</li>
     *   <li>index to remove</li>
     *   <li>expected element that should be returned</li>
     *   <li>expected list contents after removal</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulRemovalProvider() {
        return Stream.of(// Remove element at middle index from a list [1,2,3]
        org.junit.jupiter.params.provider.Arguments.of(new Integer[] { 1, 2, 3 }, 1, 2, new Integer[] { 1, 3 }), // Remove first element from a list [10,20,30]
        org.junit.jupiter.params.provider.Arguments.of(new Integer[] { 10, 20, 30 }, 0, 10, new Integer[] { 20, 30 }), // Remove last element from a list [10,20,30]
        org.junit.jupiter.params.provider.Arguments.of(new Integer[] { 10, 20, 30 }, 2, 30, new Integer[] { 10, 20 }), // Remove the only element from a single‑element list [99]
        org.junit.jupiter.params.provider.Arguments.of(new Integer[] { 99 }, 0, 99, new Integer[] {}));
    }

    /**
     * Provides scenarios that must result in {@link IndexOutOfBoundsException}.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>initial list contents</li>
     *   <li>index to remove (illegal)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> illegalIndexProvider() {
        return Stream.of(// index equal to size (list size 3, index 3)
        org.junit.jupiter.params.provider.Arguments.of(new Integer[] { 1, 2, 3 }, 3), // negative index
        org.junit.jupiter.params.provider.Arguments.of(new Integer[] { 42 }, -1), // remove from an empty list
        org.junit.jupiter.params.provider.Arguments.of(new Integer[] {}, 0));
    }

    @Test
    void removeReturnsRemovedElementAndShiftsRemainingElements() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        // when
        // remove the element at index 1 (value 20)
        Integer removed = cowaList.remove(1);
        // then
        assertEquals(20, removed, "remove(int) should return the element that was removed");
        assertEquals(2, cowaList.size(), "size should be decreased by one after removal");
        // The list should now contain 10 at index 0 and 30 at index 1.
        assertEquals(10, cowaList.get(0));
        assertEquals(30, cowaList.get(1));
        // Verify the internal array view reflects the change (GC‑free view).
        assertArrayEquals(new Integer[] { 10, 30 }, cowaList.asTypedArray(), "asTypedArray() should reflect the current state of the list");
    }

    @Test
    void removeFirstElement() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        // when
        Integer removed = cowaList.remove(0);
        // then
        assertEquals(1, removed);
        assertArrayEquals(new Integer[] { 2, 3 }, cowaList.asTypedArray(), "Removing the first element should shift the remaining elements left");
    }

    @Test
    void removeLastElement() {
        // given
        cowaList.add(5);
        cowaList.add(6);
        cowaList.add(7);
        // when
        // last index
        Integer removed = cowaList.remove(2);
        // then
        assertEquals(7, removed);
        assertArrayEquals(new Integer[] { 5, 6 }, cowaList.asTypedArray(), "Removing the last element should leave the preceding elements unchanged");
    }

    @Test
    void removeFromEmptyListThrowsException() {
        // given an empty list (cowaList is freshly created)
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.remove(0), "Removing from an empty list should throw IndexOutOfBoundsException");
    }

    @Test
    void removeWithNegativeIndexThrowsException() {
        // given
        cowaList.add(42);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.remove(-1), "Negative indices are illegal and must cause IndexOutOfBoundsException");
    }

    @Test
    void removeWithIndexEqualToSizeThrowsException() {
        // given
        cowaList.add(100);
        cowaList.add(200);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, // size is 2, valid indices are 0 and 1
        () -> cowaList.remove(2), "Index equal to size should be out of bounds");
    }

    @ParameterizedTest(name = "[{index}] remove index {1} from {0}")
    @MethodSource("successfulRemovalProvider")
    void removeByIndex_successful(Integer[] initial, int indexToRemove, Integer expectedRemoved, Integer[] expectedAfter) {
        // given – populate the list with the supplied initial data
        for (Integer i : initial) {
            cowaList.add(i);
        }
        // when
        Integer removed = cowaList.remove(indexToRemove);
        // then
        assertEquals(expectedRemoved, removed, () -> "remove(" + indexToRemove + ") should return " + expectedRemoved);
        assertArrayEquals(expectedAfter, cowaList.asTypedArray(), () -> "List content after removal should be " + java.util.Arrays.toString(expectedAfter));
        assertEquals(expectedAfter.length, cowaList.size(), "size() must match the length of the expected array");
    }

    @ParameterizedTest(name = "[{index}] remove illegal index {1} from {0}")
    @MethodSource("illegalIndexProvider")
    void removeByIndex_illegalIndexThrows(Integer[] initial, int illegalIndex) {
        // given – populate the list
        for (Integer i : initial) {
            cowaList.add(i);
        }
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.remove(illegalIndex), () -> "remove(" + illegalIndex + ") on list " + java.util.Arrays.toString(initial) + " should throw IndexOutOfBoundsException");
    }
}
