package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_removeAll_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test to avoid cross‑test contamination.
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list – not strictly required but keeps the
        // object in a known state should future tests be added.
        cowaList.clear();
    }

    /**
     * Supplies the matrix of scenarios described in the JSON document.
     */
    private static Stream<Arguments> provideRemoveAllBehaviorCases() {
        return Stream.of(// 1) two matching elements are removed
        Arguments.of("List initially contains [a, b, c]; remove [a, b]", Arrays.asList("a", "b", "c"), Arrays.asList("a", "b"), true, Collections.singletonList("c")), // 2) no elements match
        Arguments.of("List initially contains [a, b, c]; remove [x, y]", Arrays.asList("a", "b", "c"), Arrays.asList("x", "y"), false, Arrays.asList("a", "b", "c")), // 3) empty collection supplied
        Arguments.of("List initially contains [a, b, c]; remove []", Arrays.asList("a", "b", "c"), Collections.emptyList(), false, Arrays.asList("a", "b", "c")), // 4) removal attempted on an empty COWArrayList
        Arguments.of("Empty list; remove [z]", Collections.emptyList(), Collections.singletonList("z"), false, Collections.emptyList()));
    }

    @Test
    void removeAllShouldDeleteMatchingElementsAndReturnTrue() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        // 4 is not present
        Collection<Integer> toRemove = Arrays.asList(2, 4);
        // when
        boolean result = cowaList.removeAll(toRemove);
        // then
        assertTrue(result, "removeAll must return true when at least one element is removed");
        assertEquals(2, cowaList.size(), "List size should reflect the removed element");
        assertTrue(cowaList.contains(1), "Element 1 should remain");
        assertTrue(cowaList.contains(3), "Element 3 should remain");
        assertFalse(cowaList.contains(2), "Element 2 should have been removed");
    }

    @Test
    void removeAllWithNoMatchingElementsShouldReturnFalseAndLeaveListUnchanged() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        Collection<Integer> toRemove = Arrays.asList(30, 40);
        // when
        boolean result = cowaList.removeAll(toRemove);
        // then
        assertFalse(result, "removeAll must return false when nothing is removed");
        assertEquals(2, cowaList.size(), "List size must stay the same");
        assertTrue(cowaList.containsAll(Arrays.asList(10, 20)), "Original elements must stay");
    }

    @Test
    void removeAllWithEmptyCollectionShouldReturnFalseAndLeaveListUnchanged() {
        // given
        cowaList.add(5);
        cowaList.add(6);
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = cowaList.removeAll(empty);
        // then
        assertFalse(result, "removeAll on an empty collection should return false");
        assertEquals(2, cowaList.size(), "List size must stay unchanged");
        assertTrue(cowaList.containsAll(Arrays.asList(5, 6)));
    }

    @Test
    void removeAllWithNullArgumentShouldThrowNullPointerException() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        // when / then
        assertThrows(NullPointerException.class, () -> cowaList.removeAll(null), "removeAll should throw NPE when the argument collection is null");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests covering the JSON‑driven scenarios.
     *  These use a String‑based COWArrayList to keep the tests
     *  independent from the Integer list used above.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideRemoveAllBehaviorCases")
    void removeAllBehavior(String description, List<String> initialElements, Collection<String> toRemove, boolean expectedResult, List<String> expectedRemaining) throws Exception {
        // ----- arrange -------------------------------------------------
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        initialElements.forEach(list::add);
        // ----- act -----------------------------------------------------
        boolean result = list.removeAll(toRemove);
        // ----- assert --------------------------------------------------
        assertEquals(expectedResult, result, "removeAll return value does not match expectation");
        // verify size and content
        assertEquals(expectedRemaining.size(), list.size(), "List size after removeAll is incorrect");
        assertTrue(list.containsAll(expectedRemaining) && expectedRemaining.containsAll(list), "List contents after removeAll are not as expected");
        // verify that the internal 'fresh' flag is false (stale) after the call
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        assertFalse(fresh.get(), "fresh flag must be false (stale) after removeAll");
    }

    /* -------------------------------------------------------------
     *  Exception scenario – null collection argument.
     * ------------------------------------------------------------- */
    @Test
    void removeAllNullArgumentThrowsExceptionAndFreshUnchanged() throws Exception {
        // arrange
        COWArrayList<Integer> list = new COWArrayList<>(EMPTY_MODEL);
        list.add(1);
        list.add(2);
        // capture the current state of the 'fresh' flag
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicBoolean freshBefore = (AtomicBoolean) freshField.get(list);
        boolean beforeValue = freshBefore.get();
        // act / assert
        assertThrows(NullPointerException.class, () -> list.removeAll(null), "removeAll should throw NPE when the argument collection is null");
        // verify that the flag has NOT been altered by the failed call
        @SuppressWarnings("unchecked")
        AtomicBoolean freshAfter = (AtomicBoolean) freshField.get(list);
        assertEquals(beforeValue, freshAfter.get(), "fresh flag must remain unchanged when NullPointerException is thrown");
    }
}
