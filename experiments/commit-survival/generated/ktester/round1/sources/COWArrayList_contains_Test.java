package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class COWArrayList_contains_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    /**
     * Wrapper whose {@code equals()} returns true when compared to a specific
     * String value. Used to verify that {@code contains} relies on {@code equals()}
     * of the stored element.
     */
    private static final class Wrapper {

        private final String match;

        Wrapper(String match) {
            this.match = match;
        }

        @Override
        public boolean equals(Object obj) {
            return Objects.equals(match, obj);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(match);
        }
    }

    /**
     * Object whose {@code equals()} deliberately throws {@link IllegalArgumentException}.
     */
    private static final class BadEquals {

        @Override
        public boolean equals(Object obj) {
            throw new IllegalArgumentException("Bad equals");
        }
    }

    /**
     * Object whose {@code equals()} deliberately throws {@link NullPointerException}.
     */
    private static final class BadEqualsNPE {

        @Override
        public boolean equals(Object obj) {
            throw new NullPointerException("Bad equals NPE");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh instance
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        list.clear();
    }

    private static Stream<Arguments> provideBasicContainsCases() {
        return Stream.of(// Empty list, any non‑null object → false
        Arguments.of("any", Collections.emptyList(), false, "Calling contains on an empty COWArrayList should return false for any non‑null object."), // After adding "a" and "b", contains("a") → true
        Arguments.of("a", Arrays.asList("a", "b"), true, "After adding \"a\" and \"b\" to the list, contains(\"a\") must return true."), // Same list, contains("c") → false
        Arguments.of("c", Arrays.asList("a", "b"), false, "List contains \"a\" and \"b\"; searching for a non‑present element \"c\" should return false."), // Integer list 1,2,3 → contains(2) true
        Arguments.of(2, Arrays.asList(1, 2, 3), true, "When integers 1, 2, 3 are added, contains(2) (an Integer) must return true."), // Integer list 1,2,3 → contains(Long 2L) false (different type)
        Arguments.of(2L, Arrays.asList(1, 2, 3), false, "List holds Integer objects; searching with a Long value 2L (different type) should return false because equals() differs."), // contains(null) on empty list → NullPointerException (CopyOnWriteArrayList behaviour)
        Arguments.of(null, Collections.emptyList(), NullPointerException.class, "CopyOnWriteArrayList does not accept null arguments for contains; passing null must throw NullPointerException."), // Duplicate entries "dup","dup" → contains("dup") true
        Arguments.of("dup", Arrays.asList("dup", "dup"), true, "List contains duplicate entries \"dup\", \"dup\"; contains(\"dup\") should still return true."), // After adding and removing "toRemove" → contains false
        Arguments.of("toRemove", Collections.singletonList("toRemove"), false, "After adding \"toRemove\" and then removing it, contains(\"toRemove\") must return false."));
    }

    private static Stream<Arguments> provideAdditionalContainsCases() {
        return Stream.of(// After clear()
        Arguments.of("x", (Consumer<COWArrayList<Object>>) list -> {
            list.add("x");
            list.add("y");
            list.clear();
        }, false, "After adding \"x\" and \"y\" to the list and then calling clear(), contains(\"x\") must return false because the list is empty."), // addIfAbsent called twice
        Arguments.of("z", (Consumer<COWArrayList<Object>>) list -> {
            list.addIfAbsent("z");
            list.addIfAbsent("z");
        }, true, "Calling addIfAbsent(\"z\") twice should leave a single \"z\" in the list; contains(\"z\") must return true."), // Custom wrapper with equals() returning true for "foo"
        Arguments.of("foo", (Consumer<COWArrayList<Object>>) list -> {
            list.add(new Wrapper("foo"));
        }, true, "A custom Wrapper object whose equals() method returns true when compared to the String \"foo\" is added; contains(\"foo\") should therefore return true."), // addAll collection ["p","q","r"]
        Arguments.of("q", (Consumer<COWArrayList<Object>>) list -> {
            list.addAll(Arrays.asList("p", "q", "r"));
        }, true, "After addAll(Collection) with [\"p\", \"q\", \"r\"], contains(\"q\") must return true."), // Boolean.TRUE added
        Arguments.of(true, (Consumer<COWArrayList<Object>>) list -> {
            list.add(Boolean.TRUE);
        }, true, "After adding Boolean.TRUE to the list, contains(true) must return true."), // Large collection of 1000 strings, check last element
        Arguments.of("element999", (Consumer<COWArrayList<Object>>) list -> {
            List<String> many = new ArrayList<>(1000);
            for (int i = 0; i < 1000; i++) {
                many.add("element" + i);
            }
            list.addAll(many);
        }, true, "After populating the list with 1000 sequential strings (\"element0\" … \"element999\"), contains(\"element999\") must return true, testing behavior on a large collection."));
    }

    private static Stream<Arguments> provideExceptionPropagationCases() {
        return Stream.of(Arguments.of(new BadEquals(), IllegalArgumentException.class, "A list containing any element is queried with an object whose equals() method throws IllegalArgumentException; the exception should propagate from contains."), Arguments.of(new BadEqualsNPE(), NullPointerException.class, "A list containing any element is queried with an object whose equals() method throws NullPointerException; the exception should propagate from contains."));
    }

    @Test
    void containsShouldReturnTrueWhenElementIsPresent() {
        // given
        list.add(10);
        list.add(20);
        // when
        boolean contains10 = list.contains(10);
        boolean contains20 = list.contains(20);
        // then
        assertTrue(contains10, "List should contain element 10");
        assertTrue(contains20, "List should contain element 20");
    }

    @Test
    void containsShouldReturnFalseWhenElementIsAbsent() {
        // given
        list.add(1);
        list.add(2);
        // when
        boolean contains3 = list.contains(3);
        boolean containsMinus1 = list.contains(-1);
        // then
        assertFalse(contains3, "List should not contain element 3");
        assertFalse(containsMinus1, "List should not contain element -1");
    }

    @Test
    void containsShouldHandleNullValues() {
        // given
        list.add(null);
        list.add(5);
        // when
        boolean containsNull = list.contains(null);
        boolean contains5 = list.contains(5);
        boolean containsOther = list.contains(99);
        // then
        assertTrue(containsNull, "List should contain null after it was added");
        assertTrue(contains5, "List should contain element 5");
        assertFalse(containsOther, "List should not contain element that was never added");
    }

    @Test
    void containsShouldReturnFalseAfterRemoval() {
        // given
        list.add(42);
        assertTrue(list.contains(42), "Pre‑condition: element must be present before removal");
        // when
        list.remove(Integer.valueOf(42));
        // then
        assertFalse(list.contains(42), "Element should no longer be present after removal");
    }

    @Test
    void containsShouldReturnFalseForDifferentObjectTypes() {
        // given
        list.add(100);
        // when
        // different type
        boolean containsString = list.contains("100");
        boolean containsObject = list.contains(new Object());
        // then
        assertFalse(containsString, "List should not consider a String equal to an Integer");
        assertFalse(containsObject, "List should not contain unrelated object instances");
    }

    /**
     * Simple contains checks on a fresh list (empty or pre‑populated).
     */
    @ParameterizedTest(name = "{index}: contains({0}) → {2}")
    @MethodSource("provideBasicContainsCases")
    void containsBasicScenarios(Object input, List<?> initialElements, Object expectedResult, String description) {
        // Arrange: create a list of the appropriate generic type
        COWArrayList<Object> localList = new COWArrayList<>(new Object[0]);
        if (initialElements != null) {
            initialElements.forEach(localList::add);
        }
        // Act & Assert
        if (expectedResult instanceof Class) {
            // Expected an exception
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedResult;
            assertThrows(ex, () -> localList.contains(input), description);
        } else {
            boolean result = localList.contains(input);
            assertEquals(expectedResult, result, description);
        }
    }

    /**
     * Additional scenarios that involve clear(), addIfAbsent(), custom equals(),
     * addAll() and large collections.
     */
    @ParameterizedTest(name = "{index}: contains({0}) → {2}")
    @MethodSource("provideAdditionalContainsCases")
    void containsAdditionalScenarios(Object input, Consumer<COWArrayList<Object>> mutator, Object expectedResult, String description) {
        COWArrayList<Object> localList = new COWArrayList<>(new Object[0]);
        // Apply the mutation (add, clear, etc.)
        mutator.accept(localList);
        // Act & Assert
        if (expectedResult instanceof Class) {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedResult;
            assertThrows(ex, () -> localList.contains(input), description);
        } else {
            boolean result = localList.contains(input);
            assertEquals(expectedResult, result, description);
        }
    }

    /**
     * Tests that exceptions thrown from a queried object's {@code equals()}
     * are propagated by {@code contains}.
     */
    @ParameterizedTest(name = "{index}: contains(badEquals) → throws {2}")
    @MethodSource("provideExceptionPropagationCases")
    void containsExceptionPropagation(Object badObject, Class<? extends Throwable> expectedException, String description) {
        // Prepare a list that contains at least one regular element so that
        // the underlying CopyOnWriteArrayList will iterate and call equals().
        COWArrayList<Object> localList = new COWArrayList<>(new Object[0]);
        localList.add("regular");
        // Act & Assert
        assertThrows(expectedException, () -> localList.contains(badObject), description);
    }
}
