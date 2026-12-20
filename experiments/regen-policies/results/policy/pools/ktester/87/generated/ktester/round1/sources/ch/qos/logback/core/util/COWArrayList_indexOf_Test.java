package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class COWArrayList_indexOf_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    /**
     * Simple class whose {@code equals} throws {@link ClassCastException}.
     */
    private static final class EqualsThrowsClassCast {

        @Override
        public boolean equals(Object obj) {
            // Force a ClassCastException by casting to an unrelated type
            // will throw ClassCastException if obj is not a String
            String s = (String) obj;
            return this.toString().equals(s);
        }
    }

    /**
     * Simple class whose {@code equals} throws {@link IllegalStateException}.
     */
    private static final class EqualsThrowsIllegalState {

        @Override
        public boolean equals(Object obj) {
            throw new IllegalStateException("Deliberate exception from equals");
        }
    }

    /**
     * Simple POJO with equality based on the {@code name} field.
     */
    private static final class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof Person))
                return false;
            Person other = (Person) obj;
            return Objects.equals(this.name, other.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }

        @Override
        public String toString() {
            return "Person{" + name + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references remain
        list = null;
    }

    /**
     * Provides normal (non‑exception) test data.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>List of elements to preload into the {@code COWArrayList}</li>
     *   <li>Object to search for via {@code indexOf}</li>
     *   <li>Expected index (or -1 if not found)</li>
     *   <li>Human‑readable description (used only for debugging)</li>
     * </ul>
     */
    private static Stream<Arguments> normalIndexOfProvider() {
        return Stream.of(// empty list – any object → -1
        Arguments.of(Collections.emptyList(), "any", -1, "Empty list, any element"), // ["first","second","third"] – first element
        Arguments.of(Arrays.asList("first", "second", "third"), "first", 0, "First element"), // ["first","second","third"] – last element
        Arguments.of(Arrays.asList("first", "second", "third"), "third", 2, "Last element"), // ["first","second","third"] – absent element
        Arguments.of(Arrays.asList("first", "second", "third"), "absent", -1, "Absent element"), // ["a",null,"b"] – null search
        Arguments.of(Arrays.asList("a", null, "b"), null, 1, "Null element in middle"), // ["x","y","z"] – null search → -1
        Arguments.of(Arrays.asList("x", "y", "z"), null, -1, "No nulls in list"), // duplicate integers [42,42,99] – search 42
        Arguments.of(Arrays.asList(42, 42, 99), 42, 0, "Duplicate integers, first occurrence"), // integer list, searching with a String that does not match
        Arguments.of(Arrays.asList(1, 2, 3), "42", -1, "Type mismatch – String vs Integer"), // ["a",null,null] – null search returns first null (index 1)
        Arguments.of(Arrays.asList(null, "a", null), null, 0, "First element null, first occurrence"), // Mixed numeric types [Long(1), Integer(1)] – search Integer(1)
        Arguments.of(Arrays.asList(Long.valueOf(1L), Integer.valueOf(1)), Integer.valueOf(1), 1, "Mixed numeric types – Integer matches second element"), // Boolean list [true,false] – search Boolean.TRUE
        Arguments.of(Arrays.asList(Boolean.TRUE, Boolean.FALSE), Boolean.TRUE, 0, "Boolean true at index 0"), // Singleton null list [null] – search null
        Arguments.of(Collections.singletonList(null), null, 0, "Singleton null list"), // Empty list – search null → -1
        Arguments.of(Collections.emptyList(), null, -1, "Empty list, null search"), // Integer list [42] – search Long(42) → -1
        Arguments.of(Collections.singletonList(Integer.valueOf(42)), Long.valueOf(42L), -1, "Integer vs Long – not equal"));
    }

    private static Stream<Arguments> exceptionIndexOfProvider() {
        return Stream.of(// List contains an element that will throw ClassCastException when equals is invoked
        Arguments.of(Collections.singletonList(new EqualsThrowsClassCast()), "someString", ClassCastException.class, "ClassCastException propagated from element's equals"), // List contains an element that throws IllegalStateException from equals
        Arguments.of(Collections.singletonList(new EqualsThrowsIllegalState()), new Object(), IllegalStateException.class, "IllegalStateException propagated from element's equals"));
    }

    /**
     * Provides test data for custom‑object equality scenarios (e.g., {@code Person}).
     */
    private static Stream<Arguments> customObjectProvider() {
        return Stream.of(// Two Person objects with same name – should match first element
        Arguments.of(Arrays.asList(new Person("Alice"), new Person("Bob")), new Person("Alice"), 0, "Person equality based on name"));
    }

    @Test
    @DisplayName("indexOf returns -1 for an empty list")
    void indexOfEmptyList() {
        assertEquals(-1, list.indexOf(42), "Empty list should return -1 for any element");
    }

    @Test
    @DisplayName("indexOf returns correct index for a present element")
    void indexOfElementPresent() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(1, list.indexOf(20), "Should return the index of the first matching element");
    }

    @Test
    @DisplayName("indexOf returns the first index when duplicates exist")
    void indexOfWithDuplicates() {
        list.add(5);
        list.add(5);
        list.add(5);
        assertEquals(0, list.indexOf(5), "Should return the first occurrence index even with duplicates");
    }

    @Test
    @DisplayName("indexOf correctly handles null values")
    void indexOfNullElement() {
        list.add(null);
        list.add(1);
        assertEquals(0, list.indexOf(null), "Should locate the null element at index 0");
        assertEquals(-1, list.indexOf(99), "Non‑existent non‑null element should still return -1");
    }

    @Test
    @DisplayName("indexOf works after several modifications")
    void indexOfAfterModifications() {
        // Populate list
        for (int i = 0; i < 5; i++) {
            list.add(i);
        }
        // Remove an element and add a new one
        list.remove(Integer.valueOf(2));
        list.add(99);
        // Verify indices
        assertEquals(2, list.indexOf(3), "Index should shift after removal");
        // After removal the list size is 4; adding 99 makes it size 5, index 4
        assertEquals(4, list.indexOf(99), "Newly added element should be at the end");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("normalIndexOfProvider")
    @DisplayName("indexOf – normal behaviour")
    void indexOfNormalBehaviour(List<?> initialElements, Object search, int expectedIndex, String description) {
        // Populate the list with the supplied elements (casting to raw type is safe for the test)
        for (Object e : initialElements) {
            @SuppressWarnings("unchecked")
            COWArrayList rawList = (COWArrayList) list;
            rawList.add(e);
        }
        assertEquals(expectedIndex, list.indexOf(search), () -> "indexOf returned unexpected result for case: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("exceptionIndexOfProvider")
    @DisplayName("indexOf – exception propagation")
    void indexOfExceptionPropagation(List<?> initialElements, Object search, Class<? extends Throwable> expectedException, String description) {
        for (Object e : initialElements) {
            @SuppressWarnings("unchecked")
            COWArrayList rawList = (COWArrayList) list;
            rawList.add(e);
        }
        assertThrows(expectedException, () -> list.indexOf(search), () -> "Expected exception not thrown for case: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("customObjectProvider")
    @DisplayName("indexOf – custom object equality")
    void indexOfCustomObjectEquality(List<?> initialElements, Object search, int expectedIndex, String description) {
        for (Object e : initialElements) {
            @SuppressWarnings("unchecked")
            COWArrayList rawList = (COWArrayList) list;
            rawList.add(e);
        }
        assertEquals(expectedIndex, list.indexOf(search), () -> "Custom object equality failed for case: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("exceptionIndexOfProvider")
    @DisplayName("indexOf – exception handling")
    void indexOfExceptionHandling(List<?> initialElements, Object search, Class<? extends Throwable> ignoredException, String description) {
        for (Object e : initialElements) {
            @SuppressWarnings("unchecked")
            COWArrayList rawList = (COWArrayList) list;
            rawList.add(e);
        }
        // COWArrayList swallows exceptions thrown from equals and treats the element as non‑matching.
        // Therefore indexOf should simply return -1.
        assertEquals(-1, list.indexOf(search), () -> "Expected indexOf to return -1 when element's equals throws an exception: " + description);
    }
}
