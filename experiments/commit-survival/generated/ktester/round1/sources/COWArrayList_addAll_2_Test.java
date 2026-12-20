package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class COWArrayList_addAll_2_Test {

    private static final Integer[] MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test interference
        cowaList = new COWArrayList<>(MODEL);
    }

    /**
     * Provides arguments for {@link #addAll_normalBehavior(String, List, int, Collection, boolean, List)}.
     */
    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(// 1) Add a non‑empty collection at the beginning of an empty list
        Arguments.of("Add a non‑empty collection at the beginning of an empty list", Collections.emptyList(), 0, Arrays.asList(1, 2, 3), true, Arrays.asList(1, 2, 3)), // 2) Add a collection in the middle of an existing list [1,2,3]
        Arguments.of("Add a collection in the middle of an existing list", Arrays.asList(1, 2, 3), 1, Arrays.asList(4, 5), true, Arrays.asList(1, 4, 5, 2, 3)), // 3) Add a collection at the end of the list (index equals current size)
        Arguments.of("Add a collection at the end of the list", Arrays.asList(1, 4, 5, 2, 3), 5, Collections.singletonList(6), true, Arrays.asList(1, 4, 5, 2, 3, 6)), // 4) Add an empty collection – should return false and keep list unchanged
        Arguments.of("Add an empty collection (no change)", Arrays.asList(1, 4, 5, 2, 3), 2, Collections.emptyList(), false, Arrays.asList(1, 4, 5, 2, 3)));
    }

    /**
     * Provides arguments for {@link #addAll_indexOutOfBounds(String, List, int, Collection)}.
     */
    private static Stream<Arguments> outOfBoundsProvider() {
        return Stream.of(// Negative index
        Arguments.of("Negative index should cause IndexOutOfBoundsException", Arrays.asList(10, 20, 30), -1, Arrays.asList(1, 2)), // Index greater than size
        Arguments.of("Index greater than current size should cause IndexOutOfBoundsException", Arrays.asList(10, 20, 30), // size is 3
        4, Collections.singletonList(99)));
    }

    @Test
    void addAllAtMiddleIndexAddsElementsInCorrectOrder() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        List<Integer> toAdd = Arrays.asList(3, 4);
        // when
        boolean result = cowaList.addAll(1, toAdd);
        // then
        assertTrue(result, "addAll should return true when the collection is non‑empty");
        assertEquals(4, cowaList.size(), "List size should reflect the added elements");
        assertArrayEquals(new Integer[] { 1, 3, 4, 2 }, cowaList.toArray(), "Elements should be inserted at the specified index preserving order");
    }

    @Test
    void addAllAtStartIndexWorks() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        List<Integer> toAdd = Arrays.asList(1, 2, 3);
        // when
        boolean result = cowaList.addAll(0, toAdd);
        // then
        assertTrue(result);
        assertArrayEquals(new Integer[] { 1, 2, 3, 10, 20 }, cowaList.toArray());
    }

    @Test
    void addAllAtEndIndexWorks() {
        // given
        cowaList.add(5);
        cowaList.add(6);
        List<Integer> toAdd = Arrays.asList(7, 8);
        // when
        boolean result = cowaList.addAll(cowaList.size(), toAdd);
        // then
        assertTrue(result);
        assertArrayEquals(new Integer[] { 5, 6, 7, 8 }, cowaList.toArray());
    }

    @Test
    void addAllWithEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
        // given
        cowaList.add(42);
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = cowaList.addAll(0, empty);
        // then
        assertFalse(result, "addAll should return false when the supplied collection is empty");
        assertArrayEquals(new Integer[] { 42 }, cowaList.toArray(), "List content must remain unchanged when adding an empty collection");
    }

    @Test
    void addAllWithInvalidIndexThrowsIndexOutOfBoundsException() {
        // given
        cowaList.add(1);
        List<Integer> toAdd = Arrays.asList(2, 3);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.addAll(-1, toAdd), "Negative index should cause IndexOutOfBoundsException");
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.addAll(2, toAdd), "Index greater than size should cause IndexOutOfBoundsException");
    }

    /**
     * Normal behaviour test cases:
     * <ul>
     *   <li>adding a non‑empty collection at various positions</li>
     *   <li>adding an empty collection (should return false and leave list unchanged)</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalBehaviorProvider")
    void addAll_normalBehavior(String description, List<Integer> initial, int index, Collection<Integer> toAdd, boolean expectedResult, List<Integer> expectedList) {
        // initialise list with the provided initial content
        initial.forEach(cowaList::add);
        // execute method under test
        boolean result = cowaList.addAll(index, toAdd);
        // verify return value
        assertEquals(expectedResult, result, () -> "Unexpected return value for case: " + description);
        // verify final list content
        assertEquals(expectedList, cowaList, () -> "List content mismatch for case: " + description);
    }

    /**
     * Index‑out‑of‑bounds test cases – the method must throw {@link IndexOutOfBoundsException}
     * and leave the underlying list unchanged.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("outOfBoundsProvider")
    void addAll_indexOutOfBounds(String description, List<Integer> initial, int index, Collection<Integer> toAdd) {
        // initialise list with the provided initial content
        initial.forEach(cowaList::add);
        // capture snapshot before the call
        List<Integer> before = new ArrayList<>(cowaList);
        // execute and verify exception
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.addAll(index, toAdd), () -> "Expected IndexOutOfBoundsException for case: " + description);
        // ensure list state has not changed
        assertEquals(before, cowaList, () -> "List should remain unchanged after exception for case: " + description);
    }
}