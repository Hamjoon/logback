import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class COWArrayList_contains_Test {

    /**
     * Model array required by the {@link COWArrayList} constructor.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
//     private COWArrayList<Integer> list;

    class EqualsOverride {

        private final String id;

        EqualsOverride(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if ((o == null) || (getClass() != o.getClass()))
                return false;
            EqualsOverride that = ((EqualsOverride) (o));
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return ("EqualsOverride{" + id) + '}';
        }
    }

//     class EqualsOverride {

        private final String id;

        EqualsOverride(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if ((o == null) || (getClass() != o.getClass()))
                return false;
            EqualsOverride that = ((EqualsOverride) (o));
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return ("EqualsOverride{" + id) + '}';
        }
    }

    /**
     * Simple holder so that a lambda can access the list created in the test method.
     */
    private static class ListPreparerHolder {

//         static COWArrayList<Object> currentList;
    }

    /**
     * An object whose {@code equals} method deliberately throws a {@link RuntimeException}.
     */
    static class BadEqualsInstance {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Deliberate exception from equals");
        }
    }

    /**
     * An object whose {@code equals} implementation casts the argument without an instanceof check.
     */
    static class ClassCastEquals {

        @Override
        public boolean equals(Object o) {
            // Direct cast – will throw ClassCastException if o is not a ClassCastEquals.
            ClassCastEquals other = ((ClassCastEquals) (o));
            return this == other;
        }
    }

    /**
     * Helper class with a custom {@code equals} implementation.
     */
//     class EqualsOverride {

        private final String id;

        EqualsOverride(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if ((o == null) || (getClass() != o.getClass()))
                return false;
            EqualsOverride that = ((EqualsOverride) (o));
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return ("EqualsOverride{" + id) + '}';
        }
    }

//     class EqualsOverride {

        private final String id;

        EqualsOverride(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if ((o == null) || (getClass() != o.getClass()))
                return false;
            EqualsOverride that = ((EqualsOverride) (o));
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return ("EqualsOverride{" + id) + '}';
        }
    }

//     class EqualsOverride {

        private final String id;

        EqualsOverride(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if ((o == null) || (getClass() != o.getClass()))
                return false;
            EqualsOverride that = ((EqualsOverride) (o));
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return ("EqualsOverride{" + id) + '}';
        }
    }

    /**
     * Helper class with a custom {@code equals} implementation.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list before each test to guarantee isolation.
        model = new Integer[0];
//         list = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        list = null;
        model = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        // Helper custom object with overridden equals (same as the outer one, but local to this method)
        class EqualsOverride {

            private final String id;

            EqualsOverride(String id) {
                this.id = id;
            }

            @Override
            public boolean equals(Object o) {
                if (this == o)
                    return true;
                if ((o == null) || (getClass() != o.getClass()))
                    return false;
                EqualsOverride that = ((EqualsOverride) (o));
                return id.equals(that.id);
            }

            @Override
            public int hashCode() {
                return id.hashCode();
            }

            @Override
            public String toString() {
                return ("EqualsOverride{" + id) + '}';
            }
        }
        // Record to bundle a query element, the expected result and a preparer runnable.
        record TestCase(Object query, boolean expected, Runnable preparer) {
        }
        TestCase[] cases = new TestCase[] { // empty list – any non‑null argument returns false
        new TestCase("any", false, () -> {
        }), // after adding 123 – contains(123) true
        new TestCase(123, true, () -> {
            // preparation will be done in the test that uses the preparer
        }), // list contains 123 only – contains(456) false
        new TestCase(456, false, () -> {
        }), // null search when list has no null – false
        new TestCase(null, false, () -> {
        }), // custom object with overridden equals – true
        new TestCase(new EqualsOverride("test"), true, () -> {
        }), // different type (String) when list holds custom objects – false
        new TestCase("different", false, () -> {
        }) };
        return Stream.of(cases).map(c -> Arguments.of(c.query, c.expected, c.preparer));
    }

//     private static Stream<Arguments> basicFunctionalityProviderWithPreparer() {
//         // Helper custom object with overridden equals
//         class EqualsOverride {
// 
//             private final String id;
// 
//             EqualsOverride(String id) {
//                 this.id = id;
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 if (this == o)
//                     return true;
//                 if ((o == null) || (getClass() != o.getClass()))
//                     return false;
//                 EqualsOverride that = ((EqualsOverride) (o));
//                 return id.equals(that.id);
//             }
// 
//             @Override
//             public int hashCode() {
//                 return id.hashCode();
//             }
// 
//             @Override
//             public String toString() {
//                 return ("EqualsOverride{" + id) + '}';
//             }
//         }
//         return Stream.of(// empty list – any non‑null argument returns false
//         Arguments.of("any", false, (Runnable) (() -> {
//             // no preparation needed
//         })), // after adding 123 – contains(123) true
//         Arguments.of(123, true, (Runnable) (() -> {
//             COWArrayList<Object> l = ListPreparerHolder.currentList;
//             l.add(123);
//         })), // list contains 123 only – contains(456) false
//         Arguments.of(456, false, (Runnable) (() -> {
//             COWArrayList<Object> l = ListPreparerHolder.currentList;
//             l.add(123);
//         })), // null search when list has no null – false
//         Arguments.of(null, false, (Runnable) (() -> {
//             // nothing added
//         })), // custom object with overridden equals – true
//         Arguments.of(new EqualsOverride("test"), true, (Runnable) (() -> {
//             COWArrayList<Object> l = ListPreparerHolder.currentList;
//             l.add(new EqualsOverride("test"));
//         })), // different type (String) when list holds only custom objects – false
//         Arguments.of("different", false, (Runnable) (() -> {
//             COWArrayList<Object> l = ListPreparerHolder.currentList;
//             l.add(new EqualsOverride("something"));
//         })));
//     }

    @Test
    void containsReturnsTrueWhenElementIsPresent() {
        // given
        list.add(10);
        list.add(20);
        // when
        boolean contains10 = list.contains(10);
        boolean contains20 = list.contains(20);
        // then
        assertTrue(contains10, "List should contain 10");
        assertTrue(contains20, "List should contain 20");
    }

    @Test
    void containsReturnsFalseWhenElementIsAbsent() {
        // given
        list.add(1);
        list.add(2);
        // when
        boolean contains3 = list.contains(3);
        boolean containsNull = list.contains(null);
        // then
        assertFalse(contains3, "List should not contain 3");
        assertFalse(containsNull, "List should not contain null when none was added");
    }

    @Test
    void containsHandlesNullWhenNullWasAdded() {
        // given
        list.add(null);
        list.add(5);
        // when
        boolean containsNull = list.contains(null);
        boolean contains5 = list.contains(5);
        // then
        assertTrue(containsNull, "List should contain null after it was added");
        assertTrue(contains5, "List should contain 5");
    }

    @Test
    void containsWorksWithDifferentObjectTypes() {
        // given
        list.add(100);
        Object stringObj = "100";
        // when
        boolean containsString = list.contains(stringObj);
        // then
        assertFalse(containsString, "List should not consider a String equal to an Integer with the same value");
    }

    @Test
    void containsOnEmptyListReturnsFalse() {
        // given: an empty list (no modifications)
        // when
        boolean containsAnything = list.contains(42);
        // then
        assertFalse(containsAnything, "Empty list should not contain any element");
    }

//     @ParameterizedTest(name = "{index}: contains({0}) → {1}")
//     @MethodSource("basicFunctionalityProvider")
//     void basicFunctionalityTests(Object element, boolean expected) {
//         COWArrayList<Object> objList = new COWArrayList<>(new Object[0]);
//         // The provider does not perform any preparation, so we just test the empty list case.
//         boolean result = objList.contains(element);
//         assertEquals(expected, result, () -> (("contains(" + element) + ") should be ") + expected);
//     }

    // Overloaded test method to accept the preparer.
//     @ParameterizedTest(name = "{index}: contains({0}) → {1}")
//     @MethodSource("basicFunctionalityProviderWithPreparer")
//     void basicFunctionalityTestsWithPreparer(Object element, boolean expected, Runnable preparer) {
//         COWArrayList<Object> objList = new COWArrayList<>(new Object[0]);
//         // expose the list to the preparer
//         ListPreparerHolder.currentList = objList;
//         try {
//             preparer.run();
//             boolean result = objList.contains(element);
//             assertEquals(expected, result, () -> (("contains(" + element) + ") should be ") + expected);
//         } finally {
//             ListPreparerHolder.currentList = null;
//         }
//     }

//     @Test
//     void containsReturnsTrueWhenDuplicateElementsExist() {
//         COWArrayList<Integer> dupList = new COWArrayList<>(new Integer[0]);
//         dupList.add(5);
//         dupList.add(5);
//         assertTrue(dupList.contains(5), "List should contain 5 even if it appears twice");
//     }

//     @Test
//     void containsReturnsFalseAfterElementRemoved() {
//         COWArrayList<Integer> removable = new COWArrayList<>(new Integer[0]);
//         removable.add(10);
//         assertTrue(removable.contains(10), "Pre‑condition: list must contain 10");
//         removable.remove(Integer.valueOf(10));
//         assertFalse(removable.contains(10), "After removal, list should no longer contain 10");
//     }

//     @Test
//     void containsReturnsFalseAfterClear() {
//         COWArrayList<String> clearable = new COWArrayList<>(new String[0]);
//         clearable.add("x");
//         assertTrue(clearable.contains("x"), "Pre‑condition: list must contain \"x\"");
//         clearable.clear();
//         assertFalse(clearable.contains("x"), "After clear, list should not contain \"x\"");
//     }

//     @Test
//     void containsRecognisesNaNCorrectly() {
//         COWArrayList<Double> nanList = new COWArrayList<>(new Double[0]);
//         nanList.add(Double.NaN);
//         assertTrue(nanList.contains(Double.NaN), "List should report containing Double.NaN");
//     }

//     @Test
//     void containsTrueForSameArrayReference() {
//         int[] arr = new int[] { 1, 2 };
//         COWArrayList<int[]> arrayList = new COWArrayList<>(new int[0][]);
//         arrayList.add(arr);
//         assertTrue(arrayList.contains(arr), "contains should be true for the exact same array reference");
//     }

//     @Test
//     void containsFalseForDifferentArrayInstanceWithSameContents() {
//         int[] arr1 = new int[] { 1, 2 };
//         int[] arr2 = new int[] { 1, 2 };
//         COWArrayList<int[]> arrayList = new COWArrayList<>(new int[0][]);
//         arrayList.add(arr1);
//         assertFalse(arrayList.contains(arr2), "contains should be false for a different int[] instance even if contents match");
//     }

//     @Test
//     void containsPropagatesRuntimeExceptionFromEquals() {
//         COWArrayList<BadEqualsInstance> listWithBad = new COWArrayList<>(new BadEqualsInstance[0]);
//         BadEqualsInstance bad = new BadEqualsInstance();
//         listWithBad.add(bad);
//         BadEqualsInstance another = new BadEqualsInstance();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> listWithBad.contains(another), "contains should propagate RuntimeException thrown by equals");
//         assertEquals("Deliberate exception from equals", ex.getMessage());
//     }

//     @Test
//     void containsPropagatesClassCastExceptionFromEquals() {
//         COWArrayList<ClassCastEquals> list = new COWArrayList<>(new ClassCastEquals[0]);
//         list.add(new ClassCastEquals());
//         // Passing a String will cause the equals implementation to cast to ClassCastEquals.
//         assertThrows(ClassCastException.class, () -> list.contains("someString"), "contains should propagate ClassCastException thrown by equals");
//     }
}