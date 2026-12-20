package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
/* Added static import for Arguments.arguments */
import static org.junit.jupiter.params.provider.Arguments.arguments;

class COWArrayList_lastIndexOf_Test {

    /**
     * Model array required by the constructor – it can be empty because the
     *  implementation copies the supplied array only when {@link #asTypedArray()}
     *  is called.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> cowaList;

    /**
     * Simple mutable point class used to test equality semantics of custom objects.
     */
    private static final class Point {

        private final int x;

        private final int y;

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
        // Create a fresh list for every test to guarantee isolation.
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no accidental state leaks between tests.
        cowaList = null;
        model = null;
    }

    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// empty list – any search returns -1
        arguments(Collections.emptyList(), "any", -1, "Empty list should return -1 for any searched object."), // single element
        arguments(List.of("A"), "A", 0, "After adding a single element \"A\", lastIndexOf(\"A\") must return index 0."), // normal list
        arguments(List.of("A", "B", "C", "D"), "C", 2, "With elements [\"A\", \"B\", \"C\", \"D\"], lastIndexOf(\"C\") should return 2."), // duplicates
        arguments(List.of("X", "Y", "X", "Z", "X"), "X", 4, "When the list contains duplicates [\"X\", \"Y\", \"X\", \"Z\", \"X\"], lastIndexOf(\"X\") must return the last occurrence index 4."), // element not present
        arguments(List.of("A", "B", "C"), "Z", -1, "Searching for an element that is not present in the list should return -1."));
    }

    static Stream<Arguments> equalitySemanticsProvider() {
        return Stream.of(arguments(List.of("A", "A"), new String("A"), 1, "Add two distinct String instances with the same content (\"A\", \"A\"). " + "The lastIndexOf should return the index of the second occurrence (1)."));
    }

    /**
     * Verifies that {@code lastIndexOf(Object)} returns the index of the *last*
     * occurrence of the supplied element.
     */
    @Test
    void lastIndexOf_returnsLastOccurrence() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        // duplicate of the first element
        cowaList.add(1);
        // when
        int idx = cowaList.lastIndexOf(1);
        // then
        assertEquals(2, idx, "lastIndexOf should return the index of the last 1");
    }

    /**
     * Verifies that {@code lastIndexOf(Object)} returns {@code -1} when the
     * element is not present in the list.
     */
    @Test
    void lastIndexOf_elementNotPresent_returnsMinusOne() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        // when
        int idx = cowaList.lastIndexOf(30);
        // then
        assertEquals(-1, idx, "lastIndexOf should return -1 when element is absent");
    }

    /**
     * Ensures that calling {@code lastIndexOf} does not modify the list – the
     * size before and after the call must be identical.
     */
    @Test
    void lastIndexOf_hasNoSideEffects() {
        // given
        cowaList.add(5);
        cowaList.add(6);
        int sizeBefore = cowaList.size();
        // when
        cowaList.lastIndexOf(5);
        // then
        assertEquals(sizeBefore, cowaList.size(), "lastIndexOf must not change the size of the list");
    }

    /**
     * Checks that {@code lastIndexOf} works correctly with {@code null}
     * arguments. {@link CopyOnWriteArrayList} does not allow {@code null}
     * elements, so the method should simply return {@code -1} without throwing.
     */
    @Test
    void lastIndexOf_nullArgument_returnsMinusOne() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        // when
        int idx = cowaList.lastIndexOf(null);
        // then
        assertEquals(-1, idx, "lastIndexOf should return -1 for null argument");
    }

    /**
     * Basic functionality: empty list, single element, duplicates, element not present.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("basicFunctionalityProvider")
    void lastIndexOf_basicFunctionality(List<String> initialElements, String search, int expected, String description) {
        // Populate the list
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        initialElements.forEach(list::add);
        // Act
        int actual = list.lastIndexOf(search);
        // Assert
        assertEquals(expected, actual, description);
    }

    /**
     * Equality semantics: distinct objects that are equal according to {@code equals()}.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("equalitySemanticsProvider")
    void lastIndexOf_equalitySemantics(List<String> initialElements, String search, int expected, String description) {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        // add distinct String instances with same content
        for (String s : initialElements) {
            list.add(new String(s));
        }
        int actual = list.lastIndexOf(search);
        assertEquals(expected, actual, description);
    }

    /**
     * Equality semantics for a custom class that overrides {@code equals()}.
     */
    @Test
    void lastIndexOf_customObjectEquality() {
        // custom Point class defined below
        COWArrayList<Point> list = new COWArrayList<>(new Point[0]);
        Point p1 = new Point(5, 10);
        Point p2 = new Point(1, 2);
        Point p3 = new Point(5, 10);
        list.add(p1);
        list.add(p2);
        list.add(p3);
        int idx = list.lastIndexOf(new Point(5, 10));
        assertEquals(2, idx, "lastIndexOf should return the index of the last matching Point (2).");
    }

    /**
     * After {@code clear()} the list must be empty and any search returns -1.
     */
    @Test
    void lastIndexOf_afterClear_returnsMinusOne() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("A", "B", "C", "Z"));
        list.clear();
        int idx = list.lastIndexOf("Z");
        assertEquals(-1, idx, "After clearing, lastIndexOf must return -1.");
    }

    /**
     * {@code addIfAbsent} should not create duplicates; the index of the element
     * stays at the first position.
     */
    @Test
    void lastIndexOf_afterAddIfAbsent_returnsFirstIndex() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addIfAbsent("K");
        // should not add a second "K"
        list.addIfAbsent("K");
        int idx = list.lastIndexOf("K");
        assertEquals(0, idx, "addIfAbsent should keep a single occurrence; lastIndexOf should be 0.");
    }

    /**
     * After {@code set(int, E)} the old value disappears and the new value appears at the same index.
     */
    @Test
    void lastIndexOf_afterSetOperation() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("A", "B", "C"));
        // replace "B" with "D"
        list.set(1, "D");
        assertEquals(-1, list.lastIndexOf("B"), "After replacement, lastIndexOf(\"B\") must return -1.");
        assertEquals(1, list.lastIndexOf("D"), "After replacement, lastIndexOf(\"D\") must return the index where it was set (1).");
    }

    /**
     * Different runtime types are not considered equal even if they represent the same numeric value.
     */
    @Test
    void lastIndexOf_differentTypeNotEqual() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        // Integer
        list.add(1);
        // Long
        int idx = list.lastIndexOf(Long.valueOf(1L));
        assertEquals(-1, idx, "Integer 1 and Long 1L are different types; lastIndexOf should return -1.");
    }

    /**
     * Large list boundary test – ensure that indexes up to 999 are handled correctly.
     */
    @Test
    void lastIndexOf_largeListBoundary() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        for (int i = 0; i < 1000; i++) {
            list.add(String.valueOf(i));
        }
        int idx = list.lastIndexOf("999");
        assertEquals(999, idx, "lastIndexOf of the last element (\"999\") must return 999.");
    }

    /**
     * After removing the only occurrence of an element, {@code lastIndexOf}
     * must return -1.
     */
    @Test
    void lastIndexOf_afterRemoval_returnsMinusOne() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("A", "B", "C"));
        // remove the only "B"
        list.remove("B");
        int idx = list.lastIndexOf("B");
        assertEquals(-1, idx, "After removing the only occurrence of \"B\", lastIndexOf should return -1.");
    }
}
