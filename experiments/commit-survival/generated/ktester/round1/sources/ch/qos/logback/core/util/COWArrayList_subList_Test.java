package ch.qos.logback.core.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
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
class COWArrayList_subList_Test {

    private COWArrayList<Integer> cowaList;

    private COWArrayList<Integer> intList;

    private COWArrayList<String> strList;

    private Integer[] intModel;

    private String[] strModel;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh integer list for tests that need numbers
        intModel = new Integer[0];
        intList = new COWArrayList<>(intModel);
        // Fresh string list for tests that need textual data
        strModel = new String[0];
        strList = new COWArrayList<>(strModel);
        // List used by the first few tests
        cowaList = new COWArrayList<>(new Integer[0]);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear both lists – not strictly required but makes the intent clear
        if (intList != null)
            intList.clear();
        if (strList != null)
            strList.clear();
        if (cowaList != null)
            cowaList.clear();
    }

    /**
     * Populate the supplied COWArrayList with the given elements.
     */
    private <T> void fill(COWArrayList<T> list, List<T> elements) {
        for (T e : elements) {
            list.add(e);
        }
    }

    private static Stream<Arguments> validRangeProvider() {
        return Stream.of(
                // empty sub‑list
                Arguments.of(0, 3, List.of("a", "b", "c", "d", "e"), List.of("a", "b", "c")),
                Arguments.of(2, 5, List.of("a", "b", "c", "d", "e"), List.of("c", "d", "e")),
                Arguments.of(4, 4, List.of("a", "b", "c", "d", "e"), List.of())
        );
    }

    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(
                Arguments.of(0, 1, List.of("x")),
                Arguments.of(0, 0, List.of())
        );
    }

    private static Stream<Arguments> negativeIndicesProvider() {
        return Stream.of(
                Arguments.of(-1, 2),
                Arguments.of(1, -2)
        );
    }

    @Test
    void subListBasicRange() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        // when
        List<Integer> sub = cowaList.subList(0, 2);
        // then
        assertEquals(2, sub.size(), "Sub‑list should contain two elements");
        assertEquals(10, sub.get(0));
        assertEquals(20, sub.get(1));
    }

    @Test
    void subListEmptyRange() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        // when
        List<Integer> sub = cowaList.subList(1, 1);
        // then
        assertTrue(sub.isEmpty(), "Sub‑list with identical from/to indices must be empty");
    }

    @Test
    void subListThrowsOnInvalidIndices() {
        // given
        cowaList.add(5);
        cowaList.add(6);
        // when / then
        assertThrows(IndexOutOfBoundsException.class,
                () -> cowaList.subList(-1, 1),
                "Negative fromIndex should throw IndexOutOfBoundsException");
        assertThrows(IndexOutOfBoundsException.class,
                () -> cowaList.subList(0, 3),
                "toIndex greater than size should throw IndexOutOfBoundsException");
        assertThrows(IllegalArgumentException.class,
                () -> cowaList.subList(2, 1),
                "fromIndex greater than toIndex should throw IllegalArgumentException");
    }

    @Test
    void subListIsSnapshotOfUnderlyingCopyOnWriteArrayList() {
        // given
        cowaList.add(100);
        cowaList.add(200);
        List<Integer> snapshot = cowaList.subList(0, 2);
        // when: modify the original list after the snapshot is taken
        cowaList.add(300);
        // then: the previously obtained sub‑list must not reflect the new element
        assertEquals(2, snapshot.size(), "Snapshot size must stay unchanged after modification of the original list");
        assertEquals(List.of(100, 200), snapshot);
    }

    // ---------- valid ranges ----------
    @ParameterizedTest(name = "[{index}] subList({0},{1}) on [{2}] → {3}")
    @MethodSource("validRangeProvider")
    void subListValidRanges(int from, int to, List<String> initial, List<String> expected) {
        fill(strList, initial);
        List<String> sub = strList.subList(from, to);
        assertEquals(expected, sub, "subList result does not match expected values");
    }

    // ---------- empty list ----------
    @Test
    void subListOnEmptyListReturnsEmpty() {
        // list is already empty
        List<String> sub = strList.subList(0, 0);
        assertTrue(sub.isEmpty(), "subList on an empty list should be empty");
    }

    // ---------- single element list ----------
    @ParameterizedTest(name = "[{index}] subList({0},{1}) on single‑element list → {2}")
    @MethodSource("singleElementProvider")
    void subListSingleElement(int from, int to, List<String> expected) {
        fill(strList, List.of("x"));
        List<String> sub = strList.subList(from, to);
        assertEquals(expected, sub);
    }

    // ---------- negative indices ----------
    @ParameterizedTest(name = "[{index}] subList({0},{1}) → throws IndexOutOfBoundsException")
    @MethodSource("negativeIndicesProvider")
    void subListNegativeIndices(int from, int to) {
        fill(strList, List.of("a", "b", "c"));
        assertThrows(IndexOutOfBoundsException.class,
                () -> strList.subList(from, to),
                "Negative indices must cause IndexOutOfBoundsException");
    }

    // ---------- fromIndex greater than toIndex ----------
    @Test
    void subListFromGreaterThanToThrowsIllegalArgument() {
        fill(strList, List.of("a", "b", "c"));
        assertThrows(IllegalArgumentException.class,
                () -> strList.subList(3, 2),
                "fromIndex > toIndex must throw IllegalArgumentException");
    }

    // ---------- toIndex beyond size ----------
    @Test
    void subListToIndexBeyondSizeThrowsIndexOutOfBounds() {
        fill(strList, List.of("a", "b", "c"));
        assertThrows(IndexOutOfBoundsException.class,
                () -> strList.subList(0, 10),
                "toIndex beyond list size must throw IndexOutOfBoundsException");
    }

    // ---------- snapshot immutability ----------
    @Test
    void subListSnapshotRemainsUnchangedAfterOriginalModification() {
        // initial list ["a","b","c"]
        fill(strList, List.of("a", "b", "c"));
        // expect ["a","b"]
        List<String> snapshot = strList.subList(0, 2);
        // modify original list after snapshot creation
        strList.add("d");
        // snapshot must still contain the original elements only
        assertEquals(List.of("a", "b"), snapshot,
                "Snapshot must not reflect modifications made to the original list after subList creation");
    }

    // ---------- mutating operations on subList ----------
    @Test
    void subListMutatingOperationThrowsUnsupportedOperation() {
        fill(strList, List.of("a", "b", "c"));
        List<String> sub = strList.subList(0, 2);
        // According to CopyOnWriteArrayList's contract, mutating the sub‑list is unsupported
        assertThrows(UnsupportedOperationException.class,
                sub::clear,
                "Mutating operations on the subList should throw UnsupportedOperationException");
    }
}