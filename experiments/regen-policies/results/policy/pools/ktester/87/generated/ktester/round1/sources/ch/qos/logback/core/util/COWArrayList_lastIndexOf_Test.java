package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.stream.Stream;

class COWArrayList_lastIndexOf_Test {

    private COWArrayList<Integer> cowaList;

    private Integer[] model;

    /**
     * Simple point class with proper {@code equals}/{@code hashCode}
     * implementation so that {@link COWArrayList#lastIndexOf(Object)} can rely
     * on equality semantics.
     */
    private static final class Point {

        final int x;

        final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Point))
                return false;
            Point p = (Point) o;
            return x == p.x && y == p.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "Point(" + x + "," + y + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list for each test.
        // An empty array is sufficient – the constructor accepts a var‑args array.
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        cowaList = null;
        model = null;
    }

    /**
     * Provides test data for the "basic and edge cases" group.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>a {@code List<Object>} representing the initial list content,
     *   <li>the search object {@code o},
     *   <li>the expected index,
     *   <li>a textual description (used only for readability).
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> basicAndEdgeCases() {
        return // empty list – any object returns -1
        Stream.// empty list – any object returns -1
        of(// single element "A"
        org.junit.jupiter.params.provider.Arguments.of(List.of(), "any", -1, "Calling lastIndexOf on an empty COWArrayList should return -1 for any object."), // ["A","B","C","B"] – last B at index 3
        org.junit.jupiter.params.provider.Arguments.of(List.of("A"), "A", 0, "List contains a single element \"A\". lastIndexOf(\"A\") must return index 0."), // ["A","B","C"] – X not present
        org.junit.jupiter.params.provider.Arguments.of(List.of("A", "B", "C", "B"), "B", 3, "List = [\"A\", \"B\", \"C\", \"B\"]. The last occurrence of \"B\" is at index 3."), // ["A",null,"B"] – null at index 1
        org.junit.jupiter.params.provider.Arguments.of(List.of("A", "B", "C"), "X", -1, "List = [\"A\", \"B\", \"C\"]. The element \"X\" is not present."), // ["A","B","C"] – null absent
        org.junit.jupiter.params.provider.Arguments.of(List.of("A", null, "B"), null, 1, "List = [\"A\", null, \"B\"]. The last (and only) occurrence of null is at index 1."), // After removal scenario – start with ["A","B","C","B"], remove index 1 -> ["A","C","B"]
        org.junit.jupiter.params.provider.Arguments.of(List.of("A", "B", "C"), null, -1, "List = [\"A\", \"B\", \"C\"]. No null element is stored."), org.junit.jupiter.params.provider.Arguments.of(List.of("A", "C", "B"), "C", 1, "After removing the element at index 1 from list = [\"A\", \"B\", \"C\", \"B\"], the list becomes [\"A\", \"C\", \"B\"]."));
    }

    /**
     * Provides test data for the "additional scenarios" group.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> additionalScenarios() {
        // Helper point class instances (see inner static class Point below)
        Point p0 = new Point(0, 0);
        Point p1 = new Point(1, 2);
        Point p2 = new Point(3, 4);
        // equal to p1
        Point p3 = new Point(1, 2);
        // equal to p1
        Point p4 = new Point(1, 2);
        return // ["X","X","Y","X"] – last X at 3
        Stream.// ["X","X","Y","X"] – last X at 3
        of(// [null,null,null] – last null at 2
        org.junit.jupiter.params.provider.Arguments.of(List.of("X", "X", "Y", "X"), "X", 3, "List = [\"X\", \"X\", \"Y\", \"X\"]. The last occurrence of \"X\" is at index 3."), // [1,2,3] – search 2
        org.junit.jupiter.params.provider.Arguments.of(List.of(null, null, null), null, 2, "List = [null, null, null]. The last occurrence of null is at index 2."), // Points list – last equal point at 4
        org.junit.jupiter.params.provider.Arguments.of(List.of(1, 2, 3), 2, 1, "List = [1, 2, 3] (Integer elements). lastIndexOf(Integer.valueOf(2)) returns index 1."), // ["A","B"] then clear – search "A"
        org.junit.jupiter.params.provider.Arguments.of(List.of(p0, p1, p2, p3, p4), p1, 4, "List = [p0, p1, p2, p3, p4] where p1,p3,p4 are equal. The last equal Point(1,2) is at index 4."), // 0..999 – search 999
        org.junit.jupiter.params.provider.Arguments.of(List.of("A", "B"), "A", -1, "List = [\"A\", \"B\"], then clear() is called. After clearing, lastIndexOf(\"A\") returns -1."), // ["test"] – new String with same content
        org.junit.jupiter.params.provider.Arguments.of(generateIntegerSequence(0, 999), 999, 999, "List = [0, 1, 2, ..., 999] (1000 Integer elements). lastIndexOf(999) returns 999."), // ["A", 1, "A"] – search Integer 1
        org.junit.jupiter.params.provider.Arguments.of(List.of(new String("test")), new String("test"), 0, "List = [new String(\"test\")]. A different String instance with the same content is passed; equals works."), // ["dup","unique","dup"] – last dup at 2
        org.junit.jupiter.params.provider.Arguments.of(List.of("A", 1, "A"), 1, 1, "List = [\"A\", 1, \"A\"] (mixed types). lastIndexOf(Integer.valueOf(1)) returns index 1."), org.junit.jupiter.params.provider.Arguments.of(List.of("dup", "unique", "dup"), "dup", 2, "List = [\"dup\", \"unique\", \"dup\"]. After adding a duplicate element, lastIndexOf(\"dup\") returns the index of the second occurrence (2)."));
    }

    /**
     * Generates a list of consecutive integers from {@code start} to {@code end}
     * inclusive. Used for the large‑list test case.
     */
    private static List<Integer> generateIntegerSequence(int start, int end) {
        List<Integer> list = new ArrayList<>(end - start + 1);
        for (int i = start; i <= end; i++) {
            list.add(i);
        }
        return list;
    }

    @Test
    void lastIndexOf_singleElement_found() {
        cowaList.add(42);
        int idx = cowaList.lastIndexOf(42);
        assertEquals(0, idx, "lastIndexOf should return 0 for the only element");
    }

    @Test
    void lastIndexOf_singleElement_notFound() {
        cowaList.add(42);
        int idx = cowaList.lastIndexOf(99);
        assertEquals(-1, idx, "lastIndexOf should return -1 when element is absent");
    }

    @Test
    void lastIndexOf_multipleOccurrences_returnsLast() {
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(1);
        cowaList.add(3);
        cowaList.add(1);
        // Expected last occurrence of 1 is at index 4
        int idx = cowaList.lastIndexOf(1);
        assertEquals(4, idx, "lastIndexOf should return the index of the last occurrence");
    }

    @Test
    void lastIndexOf_nullElement_whenPresent() {
        cowaList.add(null);
        cowaList.add(5);
        cowaList.add(null);
        int idx = cowaList.lastIndexOf(null);
        assertEquals(2, idx, "lastIndexOf should correctly handle null values");
    }

    @Test
    void lastIndexOf_nullElement_whenAbsent() {
        cowaList.add(10);
        int idx = cowaList.lastIndexOf(null);
        assertEquals(-1, idx, "lastIndexOf should return -1 when null is not in the list");
    }

    @Test
    void lastIndexOf_afterRemovalsReflectsCurrentState() {
        cowaList.add(7);
        cowaList.add(8);
        cowaList.add(7);
        // Remove the element at index 2 (the last 7) – use remove(int) to target the index.
        cowaList.remove(2);
        int idx = cowaList.lastIndexOf(7);
        // Now only the first 7 remains at index 0
        assertEquals(0, idx, "lastIndexOf should reflect the list state after removals");
    }
}
