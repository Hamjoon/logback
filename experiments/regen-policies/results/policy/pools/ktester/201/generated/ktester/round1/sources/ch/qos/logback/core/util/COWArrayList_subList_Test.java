package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class COWArrayList_subList_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        cowaList = null;
    }

    /**
     * Provides normal subList scenarios extracted from the JSON test cases.
     *
     * Each argument consists of:
     *   - fromIndex
     *   - toIndex
     *   - expected list of elements (as Strings)
     *   - a short description (used only for readability)
     */
    private static Stream<Arguments> normalSubListProvider() {
        return Stream.of(// Returns a sublist containing elements from index 1 (inclusive) to 3 (exclusive)
        arguments(1, 3, List.of("b", "c"), "subList(1,3) on [a,b,c,d]"), // Empty sublist when fromIndex == toIndex at the start
        arguments(0, 0, List.of(), "subList(0,0) on [a,b,c,d]"), // Whole list
        arguments(0, 4, List.of("a", "b", "c", "d"), "subList(0,4) on [a,b,c,d]"), // Empty sublist at the end of the list
        arguments(4, 4, List.of(), "subList(4,4) on [a,b,c,d]"));
    }

    /**
     * Provides exception scenarios extracted from the JSON test cases.
     *
     * Each argument consists of:
     *   - fromIndex
     *   - toIndex
     *   - the exception class we expect
     *   - a flag indicating whether the list should be pre‑populated
     *   - a description for readability
     */
    private static Stream<Arguments> exceptionSubListProvider() {
        return Stream.of(// Negative fromIndex
        arguments(-1, 2, IndexOutOfBoundsException.class, true, "Negative fromIndex should throw IndexOutOfBoundsException"), // toIndex greater than size
        arguments(1, 5, IndexOutOfBoundsException.class, true, "toIndex > size should throw IndexOutOfBoundsException"), // fromIndex greater than toIndex
        arguments(3, 2, IllegalArgumentException.class, true, "fromIndex > toIndex should throw IllegalArgumentException"), // Empty list, toIndex = 1
        arguments(0, 1, IndexOutOfBoundsException.class, false, "subList on empty list with toIndex=1 should throw IndexOutOfBoundsException"));
    }

//     @Test
//     void subListReturnsCorrectView() {
//         // given
//         cowaList.add(10);
//         cowaList.add(20);
//         cowaList.add(30);
//         // when
//         List<Object> sub = cowaList.subList(0, 2);
//         // then
//         assertEquals(2, sub.size(), "Sublist size should be 2");
//         assertEquals(10, sub.get(0));
//         assertEquals(20, sub.get(1));
//     }

//     @Test
//     void subListIsSnapshotAndNotAffectedByLaterModifications() {
//         // given
//         cowaList.add(1);
//         cowaList.add(2);
//         cowaList.add(3);
//         // snapshot of first two elements
//         List<Object> sub = cowaList.subList(0, 2);
//         // when
//         // modify original after subList creation
//         cowaList.add(4);
//         // then
//         assertEquals(2, sub.size(), "Snapshot sublist size must remain unchanged");
//         assertArrayEquals(new Integer[] { 1, 2 }, sub.toArray(new Integer[0]));
//         // original list reflects the new element
//         assertEquals(4, cowaList.size());
//         assertEquals(4, cowaList.get(3));
//     }

    @Test
    void subListWithInvalidIndicesThrowsException() {
        // given
        cowaList.add(5);
        cowaList.add(6);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.subList(-1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.subList(0, 3));
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.subList(2, 1));
    }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("normalSubListProvider")
//     void subListNormalBehavior(int fromIndex, int toIndex, List<String> expected, String description) {
//         // Populate the list with a known sequence [a, b, c, d]
//         cowaList.add("a");
//         cowaList.add("b");
//         cowaList.add("c");
//         cowaList.add("d");
//         // Execute the method under test
//         List<Object> sub = cowaList.subList(fromIndex, toIndex);
//         // Verify that the sublist view matches the expected content
//         assertIterableEquals(expected, sub, () -> String.format("Expected sublist %s but got %s", expected, sub));
//     }

//     @ParameterizedTest(name = "{4}")
//     @MethodSource("exceptionSubListProvider")
//     void subListExceptionScenarios(int fromIndex, int toIndex, Class<? extends Throwable> expectedException, boolean populateList, String description) {
//         // Populate the list only when the scenario requires it
//         if (populateList) {
//             cowaList.add("a");
//             cowaList.add("b");
//             cowaList.add("c");
//             cowaList.add("d");
//         }
//         // Verify that the correct exception is thrown
//         assertThrows(expectedException, () -> cowaList.subList(fromIndex, toIndex), () -> String.format("Expected %s for subList(%d,%d)", expectedException.getSimpleName(), fromIndex, toIndex));
//     }
}