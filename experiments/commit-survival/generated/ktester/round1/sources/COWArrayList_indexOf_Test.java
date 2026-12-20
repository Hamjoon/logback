package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class COWArrayList_indexOf_Test {

    private COWArrayList<Integer> cowaList;

    private Integer[] model;

    /**
     * Simple value object whose equality is based on an integer field.
     */
    private static class Dummy {

        private final int value;

        Dummy(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object obj) {
            return (obj instanceof Dummy) && ((Dummy) obj).value == this.value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }

        @Override
        public String toString() {
            return "Dummy(" + value + ")";
        }
    }

    /**
     * A class that does not override equals – used to verify type‑mismatch handling.
     */
    private static class UnrelatedClass {

        @Override
        public String toString() {
            return "UnrelatedClass";
        }
    }

    /**
     * Objects of this class deliberately have a colliding {@code hashCode}
     * but {@code equals} always returns {@code false} (unless the same instance).
     */
    private static class SameHashButNotEqual {

        private final int hash;

        SameHashButNotEqual(int hash) {
            this.hash = hash;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object obj) {
            // Equality only when the same instance (default Object behavior)
            return this == obj;
        }

        @Override
        public String toString() {
            return "SameHashButNotEqual(hash=" + hash + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh instance to avoid cross‑test interference
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        cowaList = null;
        model = null;
    }

    /**
     * Provides arguments for the "COWArrayList.indexOf - branch coverage" group.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>A {@link List} with the initial elements to be added to the list.</li>
     *   <li>The object to search for.</li>
     *   <li>The expected index returned by {@code indexOf}.</li>
     *   <li>A human‑readable description (used as the test name).</li>
     * </ul>
     */
    private static Stream<Arguments> branchCoverageProvider() {
        Dummy dummy42a = new Dummy(42);
        // equal to dummy42a
        Dummy dummy42b = new Dummy(42);
        Dummy dummy99 = new Dummy(99);
        // equal to dummy99
        Dummy dummy99Alt = new Dummy(99);
        Dummy dummy100 = new Dummy(100);
        UnrelatedClass unrelated = new UnrelatedClass();
        SameHashButNotEqual sh1 = new SameHashButNotEqual(1);
        // same hash, not equal
        SameHashButNotEqual sh2 = new SameHashButNotEqual(1);
        return Stream.of(// Empty list
        Arguments.of(List.of(), "anyObject", -1, "Empty list should return -1 for any searched element."), // Simple existing element
        Arguments.of(List.of("a", "b", "c"), "b", 1, "List [\"a\",\"b\",\"c\"] – indexOf should return the position of the first matching element (1)."), // Duplicates – first occurrence
        Arguments.of(List.of("x", "y", "x"), "x", 0, "List [\"x\",\"y\",\"x\"] – indexOf must return the first occurrence (index 0) even when duplicates exist."), // Null element present
        Arguments.of(List.of("a", null, "c"), null, 1, "List [\"a\", null, \"c\"] – searching for null should return its index (1)."), // Null element absent
        Arguments.of(List.of("a", "b", "c"), null, -1, "List [\"a\", \"b\", \"c\"] – searching for null when list does not contain null should return -1."), // Dummy objects – equal instance at index 1
        Arguments.of(List.of(new Dummy(1), dummy42a, new Dummy(3)), dummy42b, 1, "List contains Dummy objects; a different Dummy instance with the same logical value (equals returns true) should be found at index 1."), // Unrelated type – not present
        Arguments.of(List.of("a", "b", "c"), unrelated, -1, "Searching for an object of a type that is not present in the list should return -1."), // SameHashButNotEqual – hash collision but not equal
        Arguments.of(List.of(sh1), sh2, -1, "List contains an object of class SameHashButNotEqual with hashCode 1 but equals returns false; searching for another instance with same hashCode must still return -1."));
    }

    private static Stream<Arguments> additionalCoverageProvider() {
        Dummy dummy99 = new Dummy(99);
        // equal to dummy99
        Dummy dummy99Alt = new Dummy(99);
        Dummy dummy100 = new Dummy(100);
        SameHashButNotEqual sh1 = new SameHashButNotEqual(1);
        // same hash, not equal
        SameHashButNotEqual sh2 = new SameHashButNotEqual(1);
        // Build a large list of Strings "0".."1000"
        List<String> largeList = new ArrayList<>(1001);
        for (int i = 0; i <= 1000; i++) {
            largeList.add(String.valueOf(i));
        }
        return Stream.of(// Last element
        Arguments.of(List.of("a", "b", "c"), "c", 2, "List [\"a\",\"b\",\"c\"] – searching for the element at the last position should return its index (2)."), // Multiple nulls – first null should be returned
        Arguments.of(List.of("a", null, null, "b"), null, 1, "List [\"a\", null, null, \"b\"] – when multiple nulls are present, indexOf must return the index of the first null occurrence (1)."), // Duplicate non‑null elements – first occurrence
        Arguments.of(List.of("d", "e", "d"), "d", 0, "List [\"d\",\"e\",\"d\"] – with duplicate non‑null elements, indexOf should return the first matching index (0)."), // Dummy equals – found at index 0
        Arguments.of(List.of(dummy99, new Dummy(1)), dummy99Alt, 0, "List contains Dummy(99) at index 0; a different Dummy instance with the same logical value (equals returns true) must be found at index 0."), // Dummy not present – different value
        Arguments.of(List.of(dummy99), dummy100, -1, "List contains Dummy(99) only; searching for a Dummy with a different value should return -1."), // SameHashButNotEqual – collision but not equal
        Arguments.of(List.of(sh1), sh2, -1, "List contains an object of class SameHashButNotEqual with hashCode 1 but equals returns false; searching for another instance with same hashCode must still return -1."), // Large list – middle element (index 500)
        Arguments.of(largeList, "500", 500, "Large list of 1001 elements (\"0\" … \"1000\"); searching for the middle element \"500\" should return 500, testing performance‑related boundary."), // Element removed before search
        Arguments.of(List.of("a", "removed", "c"), "removed", -1, "List initially [\"a\",\"removed\",\"c\"], element \"removed\" is deleted before indexOf is called; the method must return -1."));
    }

    @Test
    void indexOfShouldReturnCorrectPositionForExistingElement() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        // when
        int idx = cowaList.indexOf(20);
        // then
        assertEquals(1, idx, "indexOf should return the index of the first matching element");
    }

    @Test
    void indexOfShouldReturnMinusOneWhenElementIsAbsent() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        // when
        int idx = cowaList.indexOf(99);
        // then
        assertEquals(-1, idx, "indexOf should return -1 when the element is not present");
    }

    @Test
    void indexOfShouldHandleNullElementsCorrectly() {
        // given
        cowaList.add(null);
        cowaList.add(5);
        // when
        int idxNull = cowaList.indexOf(null);
        int idxNonNull = cowaList.indexOf(5);
        int idxMissing = cowaList.indexOf(10);
        // then
        assertEquals(0, idxNull, "indexOf should return the index of the null element");
        assertEquals(1, idxNonNull, "indexOf should return the index of a non‑null element");
        assertEquals(-1, idxMissing, "indexOf should return -1 for a missing element");
    }

    @Test
    void indexOfShouldReturnFirstOccurrenceWhenDuplicatesExist() {
        // given
        cowaList.add(42);
        cowaList.add(42);
        cowaList.add(7);
        // when
        int idx = cowaList.indexOf(42);
        // then
        assertEquals(0, idx, "indexOf must return the index of the first occurrence");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("branchCoverageProvider")
    void indexOfBranchCoverage(List<Object> initialElements, Object search, int expected, String description) {
        // given
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        initialElements.forEach(list::add);
        // when
        int actual = list.indexOf(search);
        // then
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("additionalCoverageProvider")
    void indexOfAdditionalCoverage(List<Object> initialElements, Object search, int expected, String description) {
        // given
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        initialElements.forEach(list::add);
        // Special handling for the "removed" test case: we need to delete the element before calling indexOf
        if ("removed".equals(search) && initialElements.contains("removed")) {
            list.remove("removed");
        }
        // when
        int actual = list.indexOf(search);
        // then
        assertEquals(expected, actual, description);
    }
}