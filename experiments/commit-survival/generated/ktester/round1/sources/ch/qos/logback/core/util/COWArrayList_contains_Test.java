package ch.qos.logback.core.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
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
        return Stream.of(
                Arguments.of("any", Collections.emptyList(), false,
                        "Calling contains on an empty COWArrayList should return false for any non‑null object."),
                Arguments.of("a", Arrays.asList("a", "b"), true,
                        "After adding \"a\" and \"b\" to the list, contains(\"a\") must return true."),
                Arguments.of("c", Arrays.asList("a", "b"), false,
                        "List contains \"a\" and \"b\"; searching for a non‑present element \"c\" should return false."),
                Arguments.of(2, Arrays.asList(1, 2, 3), true,
                        "When integers 1, 2, 3 are added, contains(2) (an Integer) must return true."),
                Arguments.of(2L, Arrays.asList(1, 2, 3), false,
                        "List holds Integer objects; searching with a Long value 2L (different type) should return false because equals() differs."),
                Arguments.of(null, Collections.emptyList(), NullPointerException.class,
                        "CopyOnWriteArrayList does not accept null arguments for contains; passing null must throw NullPointerException."),
                Arguments.of("dup", Arrays.asList("dup", "dup"), true,
                        "List contains duplicate entries \"dup\", \"dup\"; contains(\"dup\") should still return true."),
                Arguments.of("toRemove", Collections.singletonList("toRemove"), false,
                        "After adding \"toRemove\" and then removing it, contains(\"toRemove\") must return false.")
        );
    }

    private static Stream<Arguments> provideAdditionalContainsCases() {
        return Stream.of(
                Arguments.of("x", (Consumer<COWArrayList<Object>>) l -> {
                    l.add("x");
                    l.add("y");
                    l.clear();
                }, false,
                        "After adding \"x\" and \"y\" to the list and then calling clear(), contains(\"x\") must return false because the list is empty."),
                Arguments.of("z", (Consumer<COWArrayList<Object>>) l -> {
                    l.addIfAbsent("z");
                    l.addIfAbsent("z");
                }, true,
                        "Calling addIfAbsent(\"z\") twice should leave a single \"z\" in the list; contains(\"z\") must return true."),
                Arguments.of("foo", (Consumer<COWArrayList<Object>>) l -> {
                    l.add(new Wrapper("foo"));
                }, true,
                        "A custom Wrapper object whose equals() method returns true when compared to the String \"foo\" is added; contains(\"foo\") should therefore return true."),
                Arguments.of("q", (Consumer<COWArrayList<Object>>) l -> {
                    l.addAll(Arrays.asList("p", "q", "r"));
                }, true,
                        "After addAll(Collection) with [\"p\", \"q\", \"r\"], contains(\"q\") must return true."),
                Arguments.of(true, (Consumer<COWArrayList<Object>>) l -> {
                    l.add(Boolean.TRUE);
                }, true,
                        "After adding Boolean.TRUE to the list, contains(true) must return true."),
                Arguments.of("element999", (Consumer<COWArrayList<Object>>) l -> {
                    List<String> many = new ArrayList<>(1000);
                    for (int i = 0; i < 1000; i++) {
                        many.add("element" + i);
                    }
                    l.addAll(many);
                }, true,
                        "After populating the list with 1000 sequential strings (\"element0\" … \"element999\"), contains(\"element999\") must return true, testing behavior on a large collection.")
        );
    }

    private static Stream<Arguments> provideExceptionPropagationCases() {
        return Stream.of(
                Arguments.of(new BadEquals(), IllegalArgumentException.class,
                        "A list containing any element is queried with an object whose equals() method throws IllegalArgumentException; the exception should propagate from contains."),
                Arguments.of(new BadEqualsNPE(), NullPointerException.class,
                        "A list containing any element is queried with an object whose equals() method throws NullPointerException; the exception should propagate from contains.")
        );
    }

    @Test
    void containsShouldReturnTrueWhenElementIsPresent() {
        list.add(10);
        list.add(20);
        assertTrue(list.contains(10), "List should contain element 10");
        assertTrue(list.contains(20), "List should contain element 20");
    }

    @Test
    void containsShouldReturnFalseWhenElementIsAbsent() {
        list.add(1);
        list.add(2);
        assertFalse(list.contains(3), "List should not contain element 3");
        assertFalse(list.contains(-1), "List should not contain element -1");
    }

    @Test
    void containsShouldHandleNullValues() {
        list.add(null);
        list.add(5);
        assertTrue(list.contains(null), "List should contain null after it was added");
        assertTrue(list.contains(5), "List should contain element 5");
        assertFalse(list.contains(99), "List should not contain element that was never added");
    }

    @Test
    void containsShouldReturnFalseAfterRemoval() {
        list.add(42);
        assertTrue(list.contains(42), "Pre‑condition: element must be present before removal");
        list.remove(Integer.valueOf(42));
        assertFalse(list.contains(42), "Element should no longer be present after removal");
    }

    @Test
    void containsShouldReturnFalseForDifferentObjectTypes() {
        list.add(100);
        assertFalse(list.contains("100"), "List should not consider a String equal to an Integer");
        assertFalse(list.contains(new Object()), "List should not contain unrelated object instances");
    }

    @ParameterizedTest(name = "{index}: contains({0}) → {2}")
    @MethodSource("provideBasicContainsCases")
    void containsBasicScenarios(Object input, List<?> initialElements, Object expectedResult, String description) {
        COWArrayList<Object> localList = new COWArrayList<>(new Object[0]);
        if (initialElements != null) {
            initialElements.forEach(localList::add);
        }
        if (expectedResult instanceof Class) {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedResult;
            assertThrows(ex, () -> localList.contains(input), description);
        } else {
            boolean result = localList.contains(input);
            assertEquals(expectedResult, result, description);
        }
    }

    @ParameterizedTest(name = "{index}: contains({0}) → {2}")
    @MethodSource("provideAdditionalContainsCases")
    void containsAdditionalScenarios(Object input, Consumer<COWArrayList<Object>> mutator,
                                    Object expectedResult, String description) {
        COWArrayList<Object> localList = new COWArrayList<>(new Object[0]);
        mutator.accept(localList);
        if (expectedResult instanceof Class) {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedResult;
            assertThrows(ex, () -> localList.contains(input), description);
        } else {
            boolean result = localList.contains(input);
            assertEquals(expectedResult, result, description);
        }
    }

    @ParameterizedTest(name = "{index}: contains(badEquals) → throws {2}")
    @MethodSource("provideExceptionPropagationCases")
    void containsExceptionPropagation(Object badObject, Class<? extends Throwable> expectedException,
                                      String description) {
        COWArrayList<Object> localList = new COWArrayList<>(new Object[0]);
        localList.add("regular");
        assertThrows(expectedException, () -> localList.contains(badObject), description);
    }
}