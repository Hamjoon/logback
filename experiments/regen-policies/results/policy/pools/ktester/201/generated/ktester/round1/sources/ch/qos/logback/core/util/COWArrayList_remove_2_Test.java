package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_remove_2_Test {

    /**
     * Model array required by the constructor – can be empty because the
     *  implementation does not rely on its content.
     */
    private static final Integer[] EMPTY_MODEL = new Integer[0];

    /**
     * Fresh instance for each test.
     */
    private COWArrayList<Integer> list;

    /**
     * Fresh instance for each test.
     */
    private COWArrayList<Integer> intList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new list for every test to guarantee isolation.
        intList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list to aid GC; not strictly required.
        intList.clear();
    }

    /**
     * Helper to create a COWArrayList pre‑filled with the supplied elements.
     */
    private static <T> COWArrayList<T> createList(T... elements) {
        @SuppressWarnings("unchecked")
        COWArrayList<T> list = new COWArrayList<>((T[]) new Object[0]);
        for (T e : elements) {
            list.add(e);
        }
        return list;
    }

    /**
     * --------------------------------------------------------------
     *  Valid removal scenarios – index 0, 1 and 2 on a three‑element list.
     * --------------------------------------------------------------
     */
    private static Stream<Arguments> validRemovalProvider() {
        return Stream.of(Arguments.of(new Integer[] { 1, 2, 3 }, 0, 1, new Integer[] { 2, 3 }), Arguments.of(new Integer[] { 1, 2, 3 }, 1, 2, new Integer[] { 1, 3 }), Arguments.of(new Integer[] { 1, 2, 3 }, 2, 3, new Integer[] { 1, 2 }));
    }

    /**
     * --------------------------------------------------------------
     *  Removal with duplicate values.
     * --------------------------------------------------------------
     */
    private static Stream<Arguments> duplicateRemovalProvider() {
        return Stream.of(// remove first "dup"
        Arguments.of(new String[] { "dup", "dup", "x" }, 0, "dup", new String[] { "dup", "x" }), // remove second "dup"
        Arguments.of(new String[] { "dup", "dup", "x" }, 1, "dup", new String[] { "dup", "x" }));
    }

    @Test
    void removeAtValidIndex_returnsElementAndShrinksList() {
        // given
        intList.add(10);
        intList.add(20);
        // list now [10, 20, 30]
        intList.add(30);
        // when
        // remove element at index 1 (value 20)
        Integer removed = intList.remove(1);
        // then
        assertEquals(20, removed, "remove(int) should return the element that was removed");
        assertEquals(2, intList.size(), "list size should be decreased by one");
        assertEquals(10, intList.get(0), "first element should remain unchanged");
        assertEquals(30, intList.get(1), "element that followed the removed one should shift left");
        assertFalse(intList.contains(20), "removed element must no longer be present");
    }

    @Test
    void removeFirstElement_updatesArrayRepresentation() {
        // given
        intList.add(1);
        intList.add(2);
        // list now [1,2,3]
        intList.add(3);
        // when
        // remove first element
        Integer removed = intList.remove(0);
        // then
        assertEquals(1, removed);
        assertArrayEquals(new Integer[] { 2, 3 }, intList.asTypedArray(), "asTypedArray() must reflect the current state after removal");
    }

    @Test
    void removeLastElement_updatesArrayRepresentation() {
        // given
        intList.add(5);
        intList.add(6);
        // list now [5,6,7]
        intList.add(7);
        // when
        // remove last element
        Integer removed = intList.remove(2);
        // then
        assertEquals(7, removed);
        assertArrayEquals(new Integer[] { 5, 6 }, intList.asTypedArray(), "asTypedArray() must reflect the current state after removing the last element");
    }

    @Test
    void removeWithNegativeIndex_throwsIndexOutOfBoundsException() {
        // given
        intList.add(42);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> intList.remove(-1));
    }

    @Test
    void removeWithIndexEqualToSize_throwsIndexOutOfBoundsException() {
        // given
        intList.add(100);
        // size == 2
        intList.add(200);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> intList.remove(2));
    }

    @Test
    void removeFromEmptyList_throwsIndexOutOfBoundsException() {
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> intList.remove(0));
    }

    @ParameterizedTest(name = "remove index {1} from {0} should return {2} and leave {3}")
    @MethodSource("validRemovalProvider")
    void removeValidScenarios(Integer[] initial, int index, Integer expectedRemoved, Integer[] expectedRemaining) {
        COWArrayList<Integer> list = createList(initial);
        Integer removed = list.remove(index);
        assertEquals(expectedRemoved, removed, "Returned element must match expected");
        assertArrayEquals(expectedRemaining, list.asTypedArray(), "Remaining elements after removal must match expected");
        assertEquals(expectedRemaining.length, list.size(), "List size must reflect the number of remaining elements");
    }

    /**
     * --------------------------------------------------------------
     *  Single element removal.
     * --------------------------------------------------------------
     */
    @Test
    void removeSingleElement_returnsElementAndLeavesListEmpty() {
        COWArrayList<String> list = createList("onlyElement");
        String removed = list.remove(0);
        assertEquals("onlyElement", removed);
        assertTrue(list.isEmpty(), "List should be empty after removing its sole element");
    }

    /**
     * --------------------------------------------------------------
     *  Removal of a null element.
     * --------------------------------------------------------------
     */
    @Test
    void removeNullElement_returnsNullAndKeepsOtherElements() {
        COWArrayList<Object> list = createList(null, "a");
        Object removed = list.remove(0);
        assertNull(removed, "Removing a null element should return null");
        assertArrayEquals(new Object[] { "a" }, list.asTypedArray(), "List should contain only the non‑null element after removal");
    }

    @ParameterizedTest(name = "remove index {1} from {0} should return \"{2}\" and leave {3}")
    @MethodSource("duplicateRemovalProvider")
    void removeDuplicates(String[] initial, int index, String expectedRemoved, String[] expectedRemaining) {
        COWArrayList<String> list = createList(initial);
        String removed = list.remove(index);
        assertEquals(expectedRemoved, removed);
        assertArrayEquals(expectedRemaining, list.asTypedArray(), "Remaining elements after duplicate removal must match expected");
    }

    /**
     * --------------------------------------------------------------
     *  Empty list removal – already covered by explicit test, but kept for
     *  completeness with the JSON description.
     * --------------------------------------------------------------
     */
    @Test
    void removeFromEmptyList_throwsException_perJson() {
        // no elements
        COWArrayList<Integer> empty = createList();
        assertThrows(IndexOutOfBoundsException.class, () -> empty.remove(0));
    }

    /**
     * --------------------------------------------------------------
     *  Negative index removal – already covered, duplicated for JSON clarity.
     * --------------------------------------------------------------
     */
    @Test
    void removeWithNegativeIndex_throwsException_perJson() {
        COWArrayList<Integer> list = createList(1, 2, 3);
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(-1));
    }

    /**
     * --------------------------------------------------------------
     *  Index equal to size removal – already covered, duplicated for JSON.
     * --------------------------------------------------------------
     */
    @Test
    void removeAtIndexEqualToSize_throwsException_perJson() {
        COWArrayList<Integer> list = createList(10, 20, 30);
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(3));
    }
}
