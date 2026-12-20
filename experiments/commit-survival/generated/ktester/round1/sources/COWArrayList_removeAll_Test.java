package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import java.util.concurrent.CopyOnWriteArrayList;

class COWArrayList_removeAll_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list for each test case.
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        cowaList = null;
    }

    /**
     * Returns the current value of the private {@code fresh} flag.
     */
    private static boolean getFreshFlag(COWArrayList<?> list) throws Exception {
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        return fresh.get();
    }

    /**
     * Provides arguments for the normal {@code removeAll} scenarios.
     *
     * Each argument consists of:
     * <ul>
     *   <li>display name (description)</li>
     *   <li>initial list content</li>
     *   <li>collection passed to {@code removeAll}</li>
     *   <li>expected boolean result</li>
     *   <li>expected value of the {@code fresh} flag after the call</li>
     *   <li>expected final content of the underlying list</li>
     * </ul>
     */
    private static Stream<Arguments> removeAllProvider() {
        return Stream.of(// group: removeAll - elements are removed
        Arguments.of("removeAll - elements are removed", List.of("a", "b", "c"), List.of("a", "b"), true, false, List.of("c")), // group: removeAll - no matching elements
        Arguments.of("removeAll - no matching elements", List.of("a", "b", "c"), List.of("x", "y"), false, false, List.of("a", "b", "c")), // group: removeAll - empty collection
        Arguments.of("removeAll - empty collection", List.of("a", "b", "c"), Collections.emptyList(), false, false, List.of("a", "b", "c")), // group: removeAll - removes all elements when collection equals list
        Arguments.of("removeAll - removes all elements when collection equals list", List.of("a", "b", "c"), List.of("a", "b", "c"), true, false, Collections.emptyList()));
    }

    @Test
    void removeAllRemovesExistingElementsAndReturnsTrue() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        // 2 is present, 4 is not
        Collection<Integer> toRemove = Arrays.asList(2, 4);
        // when
        boolean result = cowaList.removeAll(toRemove);
        // then
        assertTrue(result, "removeAll should return true when at least one element is removed");
        assertEquals(2, cowaList.size(), "List size should reflect the removal");
        assertTrue(cowaList.contains(1), "Element 1 should still be present");
        assertTrue(cowaList.contains(3), "Element 3 should still be present");
        assertFalse(cowaList.contains(2), "Element 2 should have been removed");
    }

    @Test
    void removeAllWithNoMatchingElementsReturnsFalseAndLeavesListUnchanged() {
        // given
        cowaList.add(5);
        cowaList.add(6);
        // none are present
        Collection<Integer> toRemove = Arrays.asList(7, 8);
        // when
        boolean result = cowaList.removeAll(toRemove);
        // then
        assertFalse(result, "removeAll should return false when no elements are removed");
        assertEquals(2, cowaList.size(), "List size should remain unchanged");
        assertTrue(cowaList.contains(5), "Element 5 should still be present");
        assertTrue(cowaList.contains(6), "Element 6 should still be present");
    }

    @Test
    void removeAllWithEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = cowaList.removeAll(empty);
        // then
        assertFalse(result, "removeAll should return false when the supplied collection is empty");
        assertEquals(2, cowaList.size(), "List size should remain unchanged");
        assertTrue(cowaList.containsAll(Arrays.asList(10, 20)), "Original elements must remain");
    }

    /**
     * Returns a mutable copy of the underlying {@link CopyOnWriteArrayList}.
     */
    @SuppressWarnings("unchecked")
    private static <E> List<E> getUnderlyingElements(COWArrayList<E> list) throws Exception {
        Field underlyingField = COWArrayList.class.getDeclaredField("underlyingList");
        underlyingField.setAccessible(true);
        CopyOnWriteArrayList<E> underlying = (CopyOnWriteArrayList<E>) underlyingField.get(list);
        return new ArrayList<>(underlying);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("removeAllProvider")
    void testRemoveAllScenarios(String description, List<String> initialElements, Collection<String> toRemove, boolean expectedResult, boolean expectedFresh, List<String> expectedRemaining) throws Exception {
        // -------------------------------------------------
        // Arrange – populate the list with the initial data
        // -------------------------------------------------
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        for (String e : initialElements) {
            list.add(e);
        }
        // -------------------------------------------------
        // Act – invoke the method under test
        // -------------------------------------------------
        boolean result = list.removeAll(toRemove);
        // -------------------------------------------------
        // Assert – verify return value
        // -------------------------------------------------
        assertEquals(expectedResult, result, () -> "removeAll should return " + expectedResult);
        // -------------------------------------------------
        // Assert – the internal 'fresh' flag must be false (stale)
        // -------------------------------------------------
        boolean actualFresh = getFreshFlag(list);
        assertEquals(expectedFresh, actualFresh, () -> "fresh flag should be " + expectedFresh + " after removeAll");
        // -------------------------------------------------
        // Assert – underlying list state matches expectation
        // -------------------------------------------------
        List<String> actualUnderlying = getUnderlyingElements(list);
        assertEquals(expectedRemaining, actualUnderlying, () -> "Underlying list state mismatch after removeAll");
    }

    @Test
    void removeAll_nullCollection_throwsNullPointerException() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        Collection<Integer> nullCollection = null;
        // when / then
        assertThrows(NullPointerException.class, () -> cowaList.removeAll(nullCollection), "removeAll should propagate NullPointerException when passed null");
    }
}