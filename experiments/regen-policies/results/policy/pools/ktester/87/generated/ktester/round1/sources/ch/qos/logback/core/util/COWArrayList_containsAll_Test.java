package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_containsAll_Test {

    /**
     * Model array required by the constructor – can be empty.
     */
    private static final Integer[] EMPTY_MODEL = new Integer[0];

    /**
     * Instance under test – created fresh for each test method.
     */
    private COWArrayList<Integer> cowArrayList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new list for every test to guarantee isolation.
        cowArrayList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        cowArrayList = null;
    }

    static Stream<Arguments> basicPositiveProvider() {
        return Stream.of(Arguments.of(new String[] { "a", "b" }, Arrays.asList("a", "b")), Arguments.of(new String[] { "a", "b" }, Collections.emptyList()));
    }

    static Stream<Arguments> basicNegativeProvider() {
        return Stream.of(Arguments.of(new String[] { "a", "b" }, Arrays.asList("a", "c")), Arguments.of(new String[] { "a", "b" }, Collections.singleton("z")));
    }

    static Stream<Arguments> emptyListProvider() {
        return Stream.of(Arguments.of(Collections.singleton("any"), false), Arguments.of(Collections.emptyList(), true));
    }

    static Stream<Arguments> duplicateElementsProvider() {
        return Stream.of(Arguments.of(new String[] { "a", "b" }, Arrays.asList("a", "a", "b"), true), Arguments.of(new String[] { "a", "b" }, Arrays.asList("a", "a", "c"), false));
    }

    @Test
    void containsAllReturnsTrueWhenAllElementsPresent() {
        // given
        cowArrayList.add(1);
        cowArrayList.add(2);
        cowArrayList.add(3);
        Collection<Integer> subset = List.of(1, 3);
        // when
        boolean result = cowArrayList.containsAll(subset);
        // then
        assertTrue(result, "containsAll should return true when every element of the collection is present");
    }

    @Test
    void containsAllReturnsFalseWhenAnyElementMissing() {
        // given
        cowArrayList.add(10);
        cowArrayList.add(20);
        // 30 is not in the list
        Collection<Integer> superset = List.of(10, 20, 30);
        // when
        boolean result = cowArrayList.containsAll(superset);
        // then
        assertFalse(result, "containsAll should return false when at least one element is absent");
    }

    @Test
    void containsAllWithEmptyCollectionIsAlwaysTrue() {
        // given
        cowArrayList.add(42);
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = cowArrayList.containsAll(empty);
        // then
        assertTrue(result, "containsAll should return true for an empty collection regardless of list content");
    }

    @Test
    void containsAllSelfReferenceReturnsTrue() {
        // given
        cowArrayList.add(5);
        cowArrayList.add(6);
        // Use the list itself as the collection argument
        Collection<Integer> self = cowArrayList;
        // when
        boolean result = cowArrayList.containsAll(self);
        // then
        assertTrue(result, "A list must containAll itself");
    }

    @Test
    void containsAllDoesNotModifyUnderlyingList() {
        // given
        cowArrayList.add(7);
        cowArrayList.add(8);
        // snapshot
        List<Integer> before = new ArrayList<>(cowArrayList);
        Collection<Integer> query = List.of(7);
        // when
        cowArrayList.containsAll(query);
        // then
        assertEquals(before, new ArrayList<>(cowArrayList), "containsAll must not alter the list contents");
    }

    /**
     * Positive basic cases – the collection is a subset of the list.
     */
    @ParameterizedTest(name = "{index}: containsAll({0}) → true")
    @MethodSource("basicPositiveProvider")
    void containsAllBasicPositive(String[] initialElements, Collection<String> query) {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        Collections.addAll(list, initialElements);
        assertTrue(list.containsAll(query), () -> "Expected true because the list contains all elements of " + query);
    }

    /**
     * Negative basic cases – at least one element of the collection is missing.
     */
    @ParameterizedTest(name = "{index}: containsAll({0}) → false")
    @MethodSource("basicNegativeProvider")
    void containsAllBasicNegative(String[] initialElements, Collection<String> query) {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        Collections.addAll(list, initialElements);
        assertFalse(list.containsAll(query), () -> "Expected false because the list does not contain all elements of " + query);
    }

    /**
     * Null collection argument – should throw NullPointerException.
     */
    @Test
    void containsAllNullCollectionThrowsNPE() {
        cowArrayList.add(1);
        assertThrows(NullPointerException.class, () -> cowArrayList.containsAll(null), "Passing null to containsAll must throw NullPointerException");
    }

    /**
     * Underlying list empty – verify behavior for empty and non‑empty collections.
     */
    @ParameterizedTest(name = "{index}: empty list containsAll({0}) → {1}")
    @MethodSource("emptyListProvider")
    void containsAllOnEmptyList(Collection<String> query, boolean expected) {
        COWArrayList<String> emptyList = new COWArrayList<>(new String[0]);
        if (expected) {
            assertTrue(emptyList.containsAll(query));
        } else {
            assertFalse(emptyList.containsAll(query));
        }
    }

    /**
     * Handling of null elements – list contains null vs does not contain null.
     */
    @Test
    void containsAllWithNullElementPresentReturnsTrue() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add(null);
        assertTrue(list.containsAll(Collections.singleton(null)), "List contains null, so containsAll(singleton(null)) must be true");
    }

    @Test
    void containsAllWithNullElementAbsentReturnsFalse() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("notNull");
        assertFalse(list.containsAll(Collections.singleton(null)), "List does not contain null, so containsAll(singleton(null)) must be false");
    }

    /**
     * Collection with duplicate elements – duplicates should not affect the result.
     */
    @ParameterizedTest(name = "{index}: containsAll({0}) → {1}")
    @MethodSource("duplicateElementsProvider")
    void containsAllWithDuplicates(String[] initialElements, Collection<String> query, boolean expected) {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        Collections.addAll(list, initialElements);
        if (expected) {
            assertTrue(list.containsAll(query));
        } else {
            assertFalse(list.containsAll(query));
        }
    }

    /**
     * Collection with elements of a different type – should return false.
     */
    @Test
    void containsAllWithDifferentElementTypesReturnsFalse() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        // Collection contains an Integer, which cannot be found in a List<String>
        Collection<Integer> mixed = Collections.singleton(123);
        // The raw type is accepted by the method signature, but the underlying
        // CopyOnWriteArrayList will return false.
        assertFalse(list.containsAll(mixed), "A collection with an element of a different type must not be considered contained");
    }
}
