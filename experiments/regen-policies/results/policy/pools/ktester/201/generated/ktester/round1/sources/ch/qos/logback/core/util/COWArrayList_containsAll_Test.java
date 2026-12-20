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

    private Integer[] model;

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh list instance
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC – not strictly required but keeps the pattern consistent
        cowaList = null;
        model = null;
    }

    /**
     * Core scenarios for the {@code containsAll} contract.
     *
     * Each argument consists of:
     *   1. The elements that should be present in the underlying list.
     *   2. The collection passed to {@code containsAll}.
     *   3. The expected boolean result.
     *   4. A short description (used as the test name).
     */
    static Stream<Arguments> basicContainsAllProvider() {
        return Stream.of(// empty collection on empty list → true
        Arguments.of(Collections.emptyList(), Collections.emptyList(), true, "Empty collection on empty list returns true"), // all elements present → true
        Arguments.of(Arrays.asList("a", "b"), Arrays.asList("a", "b"), true, "All elements present returns true"), // missing element → false
        Arguments.of(Arrays.asList("a", "b"), Arrays.asList("a", "missing"), false, "Missing element returns false"), // both contain null → true
        Arguments.of(Collections.singletonList((Object) null), Collections.singletonList((Object) null), true, "Both list and collection contain null returns true"), // list without null but collection has null → false
        Arguments.of(Arrays.asList("a"), Collections.singletonList((Object) null), false, "Collection contains null but list does not → false"), // duplicate elements in collection, list contains them → true
        Arguments.of(Arrays.asList("a", "b"), Arrays.asList("a", "a"), true, "Duplicate elements in collection do not affect result"));
    }

    /**
     * Additional scenarios that involve different collection types,
     * null handling, type mismatches and duplicate list entries.
     */
    static Stream<Arguments> additionalContainsAllProvider() {
        return Stream.of(// non‑empty collection on empty list → false
        Arguments.of(Collections.emptyList(), Arrays.asList("a"), false, "Empty list cannot contain non‑empty collection"), // Set as collection, order irrelevant → true
        Arguments.of(Arrays.asList("a", "b"), new HashSet<>(Arrays.asList("b", "a")), true, "Set collection with same elements returns true"), // list contains null and a non‑null element, collection mirrors it → true
        Arguments.of(Arrays.asList("a", null), Arrays.asList("a", null), true, "List with null and non‑null matches collection containing both"), // list has null but collection contains an extra missing element → false
        Arguments.of(Collections.singletonList((Object) null), Arrays.asList(null, "missing"), false, "List missing one of the collection's elements returns false"), // type mismatch: String vs Integer → false
        Arguments.of(Collections.singletonList("1"), Collections.singletonList(1), false, "Different runtime types are not equal, result false"), // list has duplicate entries, collection asks for a single occurrence → true
        Arguments.of(Arrays.asList("a", "a"), Collections.singletonList("a"), true, "Duplicate list entries do not affect containment"));
    }

    @Test
    void containsAll_WithEmptyCollection_OnEmptyList_ReturnsTrue() {
        Collection<Integer> empty = Collections.emptyList();
        assertTrue(cowaList.containsAll(empty), "containsAll should return true when both the list and the collection are empty");
    }

    @Test
    void containsAll_WithAllElementsPresent_ReturnsTrue() {
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        Collection<Integer> subset = Arrays.asList(2, 3);
        assertTrue(cowaList.containsAll(subset), "containsAll should return true when all elements of the collection are present in the list");
    }

    @Test
    void containsAll_WithMissingElement_ReturnsFalse() {
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        // 4 is not in the list
        Collection<Integer> superset = Arrays.asList(2, 4);
        assertFalse(cowaList.containsAll(superset), "containsAll should return false when the collection contains an element not present in the list");
    }

    @Test
    void containsAll_WithNullCollection_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> cowaList.containsAll(null), "containsAll should throw NullPointerException when the argument collection is null");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("basicContainsAllProvider")
    void containsAll_BasicScenarios(List<Object> listElements, Collection<?> collection, boolean expected, String description) {
        // Create a fresh COWArrayList for each parameter set
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        listElements.forEach(list::add);
        assertEquals(expected, list.containsAll(collection), () -> "Failed scenario: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("additionalContainsAllProvider")
    void containsAll_AdditionalScenarios(List<Object> listElements, Collection<?> collection, boolean expected, String description) {
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        listElements.forEach(list::add);
        assertEquals(expected, list.containsAll(collection), () -> "Failed scenario: " + description);
    }

    /**
     * Explicit test for the contract that a {@code null} argument must raise
     * {@link NullPointerException}.  This is kept separate from the
     * parameterised suite to make the expectation crystal‑clear.
     */
    @Test
    void containsAll_NullArgument_ThrowsNPE() {
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        // list content does not matter
        list.add("dummy");
        assertThrows(NullPointerException.class, () -> list.containsAll(null), "containsAll should throw NullPointerException when passed a null collection");
    }
}
