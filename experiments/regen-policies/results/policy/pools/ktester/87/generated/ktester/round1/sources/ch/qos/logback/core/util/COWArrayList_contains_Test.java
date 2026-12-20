package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not strictly required but kept for consistency
@ExtendWith(MockitoExtension.class)
class COWArrayList_contains_Test {

    private COWArrayList<Integer> list;

    private Integer[] model;

    /**
     * Simple POJO whose equality is based on an `id` field.
     */
    static class Custom {

        private final int id;

        Custom(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Custom) && ((Custom) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    /**
     * Wrapper that pretends to be a String by delegating equals() to the wrapped value.
     */
    static class SubString {

        private final String value;

        SubString(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (o instanceof String) {
                return value.equals(o);
            }
            if (o instanceof SubString) {
                return value.equals(((SubString) o).value);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    /**
     * equals() always returns true – useful for testing the “argument equals” path.
     */
    static class EqualsTrue {

        @Override
        public boolean equals(Object o) {
            return true;
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }

    /**
     * equals() deliberately throws a RuntimeException.
     */
    static class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Bad equals implementation");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    /**
     * equals() casts the argument to an incompatible type, causing ClassCastException.
     */
    static class BadCastEquals {

        @Override
        public boolean equals(Object o) {
            // Force a ClassCastException by casting to String
            String s = (String) o;
            return s.equals("irrelevant");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    /**
     * equals() throws an AssertionError (a subclass of Error).
     */
    static class BadErrorEquals {

        @Override
        public boolean equals(Object o) {
            throw new AssertionError("Bad error equals");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh list instance
        model = new Integer[0];
        list = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        list = null;
        model = null;
    }

    /**
     * Supplies test data for the basic/edge‑case group.
     * Each argument consists of:
     *   1. a readable name,
     *   2. an array of initial elements (String or Custom),
     *   3. the query object,
     *   4. the expected boolean result.
     */
    static Stream<Arguments> basicEdgeProvider() {
        return Stream.of(// empty list – any query must be false
        Arguments.of("empty list → false", new Object[0], "any", false), // single element present
        Arguments.of("single element present → true", new Object[] { "hello" }, "hello", true), // missing element
        Arguments.of("missing element → false", new Object[] { "a", "b", "c" }, "missing", false), // null present among other values
        Arguments.of("null present → true", new Object[] { null, "x" }, null, true), // null absent
        Arguments.of("null absent → false", new Object[] { "x", "y" }, null, false), // duplicate entries – still true
        Arguments.of("duplicate entries → true", new Object[] { "dup", "dup", "other" }, "dup", true), // type mismatch (String list, Integer query)
        Arguments.of("type mismatch → false", new Object[] { "a", "b" }, 42, false), // custom objects – equality based on id
        Arguments.of("custom objects equal → true", new Object[] { new Custom(1), new Custom(2) }, new Custom(1), true));
    }

    @Test
    @DisplayName("contains(Object) returns false for an empty list")
    void containsOnEmptyList() {
        assertFalse(list.contains(1), "Empty list should not contain any element");
    }

    @Test
    @DisplayName("contains(Object) returns true when the element is present")
    void containsWhenElementPresent() {
        list.add(42);
        assertTrue(list.contains(42), "List should contain the added element");
    }

    @Test
    @DisplayName("contains(Object) returns false when the element is absent")
    void containsWhenElementAbsent() {
        list.add(10);
        list.add(20);
        assertFalse(list.contains(30), "List should not contain an element that was never added");
    }

    @Test
    @DisplayName("contains(Object) correctly handles null values")
    void containsWithNullValues() {
        // case 1: null not added
        assertFalse(list.contains(null), "Empty list should not contain null");
        // case 2: null added
        list.add(null);
        assertTrue(list.contains(null), "List should contain null after it has been added");
    }

    @Test
    @DisplayName("contains(Object) works after multiple modifications")
    void containsAfterMultipleModifications() {
        list.add(1);
        list.add(2);
        list.add(3);
        // remove element 2
        list.remove(Integer.valueOf(2));
        assertTrue(list.contains(1), "List should still contain 1");
        assertFalse(list.contains(2), "List should not contain 2 after removal");
        assertTrue(list.contains(3), "List should still contain 3");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("basicEdgeProvider")
    void basicAndEdgeCases(String displayName, Object[] initialElements, Object query, boolean expected) {
        // Decide which concrete COWArrayList to instantiate.
        // If the first non‑null element is a Custom we use a Custom‑typed list,
        // otherwise we fall back to a String‑typed list (the only other type used here).
        COWArrayList<?> list;
        if (initialElements.length > 0 && initialElements[0] instanceof Custom) {
            @SuppressWarnings("unchecked")
            COWArrayList<Custom> customList = new COWArrayList<>(new Custom[0]);
            for (Object o : initialElements) {
                customList.add((Custom) o);
            }
            list = customList;
        } else {
            @SuppressWarnings("unchecked")
            COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
            for (Object o : initialElements) {
                stringList.add((String) o);
            }
            list = stringList;
        }
        boolean result = list.contains(query);
        assertEquals(expected, result, () -> "Unexpected result for case: " + displayName);
    }

    @Test
    @DisplayName("contains after a series of modifications")
    void containsAfterModifications() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        // add three elements
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        assertTrue(list.contains("alpha"), "alpha must be present after addition");
        // remove one element
        list.remove("beta");
        assertFalse(list.contains("beta"), "beta must be absent after removal");
        // clear the list
        list.clear();
        assertFalse(list.contains("gamma"), "gamma must be absent after clear");
        // add two nulls and verify null is found
        list.add(null);
        list.add(null);
        assertTrue(list.contains(null), "null should be found when present multiple times");
    }

    @Test
    @DisplayName("contains works with a wrapper that equals a stored String")
    void containsWithSubclassWrapper() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("same");
        SubString wrapper = new SubString("same");
        assertTrue(list.contains(wrapper), "Wrapper whose equals compares to the underlying String must be found");
    }

    @Test
    @DisplayName("contains recognises the exact same object reference")
    void containsWithExactReference() {
        Object ref = new Object();
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        list.add(ref);
        assertTrue(list.contains(ref), "The exact same reference should be reported as contained");
    }

    @Test
    @DisplayName("contains returns true when the argument's equals() always returns true")
    void containsArgumentEqualsAlwaysTrue() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("anything");
        EqualsTrue alwaysTrue = new EqualsTrue();
        assertTrue(list.contains(alwaysTrue), "An argument whose equals() always returns true must make contains() return true");
    }

    @Test
    @DisplayName("contains propagates RuntimeException thrown from argument.equals")
    void containsPropagatesRuntimeException() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("dummy");
        BadEquals bad = new BadEquals();
        assertThrows(RuntimeException.class, () -> list.contains(bad), "RuntimeException from equals() must propagate");
    }

    @Test
    @DisplayName("contains propagates ClassCastException thrown from argument.equals")
    void containsPropagatesClassCastException() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("dummy");
        BadCastEquals bad = new BadCastEquals();
        assertThrows(ClassCastException.class, () -> list.contains(bad), "ClassCastException from equals() must propagate");
    }

    @Test
    @DisplayName("contains propagates AssertionError (Error) thrown from argument.equals")
    void containsPropagatesAssertionError() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("dummy");
        BadErrorEquals bad = new BadErrorEquals();
        assertThrows(AssertionError.class, () -> list.contains(bad), "AssertionError from equals() must propagate");
    }

    @Test
    @DisplayName("contains throws NullPointerException when underlyingList is null")
    void containsWithCorruptedInternalState() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        // Use reflection to null‑out the private field `underlyingList`
        Field field = COWArrayList.class.getDeclaredField("underlyingList");
        field.setAccessible(true);
        field.set(list, null);
        assertThrows(NullPointerException.class, () -> list.contains("any"), "Calling contains() with a null underlyingList must throw NPE");
    }
}