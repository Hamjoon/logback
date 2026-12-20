package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class COWArrayList_lastIndexOf_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    /* -------------------------------------------------------------
     *  Helper class used in the custom‑equals test case.
     * ------------------------------------------------------------- */
    private static final class CustomObj {

        private final int id;

        private final String name;

        CustomObj(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof CustomObj))
                return false;
            // equality based only on 'id'
            return this.id == ((CustomObj) obj).id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "CustomObj{id=" + id + ", name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for every test to avoid cross‑test interference.
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list – not strictly required but makes the intent clear.
        cowaList.clear();
    }

    static Stream<Arguments> provideLastIndexOfEmptyList() {
        return Stream.of(Arguments.of("anyObject", -1, "When the list is empty, any search returns -1"));
    }

    static Stream<Arguments> provideLastIndexOfSingleElement() {
        return Stream.of(Arguments.of("elem", 0, "Single non‑null element matches → index 0"), Arguments.of("missing", -1, "Single element present, searching for different object → -1"), Arguments.of(null, 0, "Single null element, searching for null → index 0"), Arguments.of("notNull", -1, "Single null element, searching for non‑null → -1"));
    }

    static Stream<Arguments> provideLastIndexOfMultipleElements() {
        return Stream.of(Arguments.of("b", 1, "Element \"b\" is at index 1"), Arguments.of("d", -1, "Element \"d\" is not present → -1"));
    }

    static Stream<Arguments> provideLastIndexOfDuplicates() {
        return Stream.of(Arguments.of("x", 4, "Last occurrence of \"x\" is at index 4"), Arguments.of("y", 1, "\"y\" appears once at index 1"), Arguments.of(null, -1, "No nulls in this list → -1"));
    }

    static Stream<Arguments> provideLastIndexOfDifferentType() {
        return Stream.of(Arguments.of(1, 0, "Integer 1 matches first element"), Arguments.of(2, -1, "Integer 2 not present → -1"), Arguments.of(1.0, -1, "Double 1.0 does not equal Integer 1 → -1"));
    }

    static Stream<Arguments> provideLastIndexOfWithCustomEquals() {
        return Stream.of(Arguments.of(new CustomObj(42, "foo"), 2, "CustomObj with id=42 appears last at index 2"));
    }

//     @Test
//     @DisplayName("lastIndexOf returns correct index for a single element")
//     void lastIndexOfSingleElement() {
//         /*
//          * Build a list that contains exactly one element.
//          * If the expected index is 0 the searched object must be present,
//          * otherwise we add a different element (or null) so that the search fails.
//          */
//         if (expected == 0) {
//             cowaList.add(o);
//         } else {
//             if (o == null) {
//                 // list contains a null, searching for a different non‑null → -1
//                 cowaList.add(null);
//             } else {
//                 // placeholder that does not equal the search object
//                 cowaList.add("elem");
//             }
//         }
//         assertEquals(expected, cowaList.lastIndexOf(o), description);
//     }

    @Test
    @DisplayName("lastIndexOf returns the last occurrence index when duplicates exist")
    void lastIndexOfWithDuplicates() {
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        // duplicate
        cowaList.add(2);
        cowaList.add(4);
        assertEquals(3, cowaList.lastIndexOf(2), "lastIndexOf should return the index of the last occurrence of the element");
    }

    @Test
    @DisplayName("lastIndexOf returns -1 when the element is not present")
    void lastIndexOfNotFound() {
        cowaList.add(10);
        cowaList.add(20);
        assertEquals(-1, cowaList.lastIndexOf(30), "lastIndexOf should return -1 when the element is absent");
    }

    @Test
    @DisplayName("lastIndexOf correctly handles null elements")
    void lastIndexOfWithNull() {
        cowaList.add(null);
        cowaList.add(5);
        cowaList.add(null);
        // The last null is at index 2
        assertEquals(2, cowaList.lastIndexOf(null), "lastIndexOf should correctly locate the last null element");
    }

    @Test
    @DisplayName("lastIndexOf works after multiple modifications")
    void lastIndexOfAfterModifications() {
        // Populate list
        for (int i = 0; i < 5; i++) {
            cowaList.add(i);
        }
        // Remove an element and add a new one
        cowaList.remove(Integer.valueOf(2));
        cowaList.add(2);
        // Now the list is [0,1,3,4,2]
        assertEquals(4, cowaList.lastIndexOf(2), "lastIndexOf should reflect the latest state of the list after modifications");
    }

    @ParameterizedTest(name = "[{index}] o={0} → expected={1}")
    @MethodSource("provideLastIndexOfEmptyList")
    @DisplayName("lastIndexOf on an empty list")
    void lastIndexOfEmptyList(Object o, int expected, String description) {
        // List is already empty.
        assertEquals(expected, cowaList.lastIndexOf(o), description);
    }

//     @ParameterizedTest(name = "[{index}] o={0} → expected={1}")
//     @MethodSource("provideLastIndexOfMultipleElements")
//     @DisplayName("lastIndexOf with multiple distinct elements")
//     void lastIndexOfMultipleElements(Object o, int expected, String description) {
//         // List ["a","b","c"]
//         cowaList.add("a");
//         cowaList.add("b");
//         cowaList.add("c");
//         assertEquals(expected, cowaList.lastIndexOf(o), description);
//     }

//     @ParameterizedTest(name = "[{index}] o={0} → expected={1}")
//     @MethodSource("provideLastIndexOfDuplicates")
//     @DisplayName("lastIndexOf with duplicate elements")
//     void lastIndexOfDuplicates(Object o, int expected, String description) {
//         // List ["x","y","x","z","x"]
//         cowaList.add("x");
//         cowaList.add("y");
//         cowaList.add("x");
//         cowaList.add("z");
//         cowaList.add("x");
//         assertEquals(expected, cowaList.lastIndexOf(o), description);
//     }

//     @ParameterizedTest(name = "[{index}] o={0} → expected={1}")
//     @MethodSource("provideLastIndexOfDifferentType")
//     @DisplayName("lastIndexOf with heterogeneous element types")
//     void lastIndexOfDifferentType(Object o, int expected, String description) {
//         // List [1, "string", 3.14]
//         cowaList.add(1);
//         cowaList.add("string");
//         cowaList.add(3.14);
//         assertEquals(expected, cowaList.lastIndexOf(o), description);
//     }

//     @ParameterizedTest(name = "[{index}] o={0} → expected={1}")
//     @MethodSource("provideLastIndexOfWithCustomEquals")
//     @DisplayName("lastIndexOf with objects that implement custom equals")
//     void lastIndexOfWithCustomEquals(Object o, int expected, String description) {
//         // List of three CustomObj instances: ids 42, 7, 42
//         cowaList.add(new CustomObj(42, "first"));
//         cowaList.add(new CustomObj(7, "middle"));
//         cowaList.add(new CustomObj(42, "last"));
//         assertEquals(expected, cowaList.lastIndexOf(o), description);
//     }
}