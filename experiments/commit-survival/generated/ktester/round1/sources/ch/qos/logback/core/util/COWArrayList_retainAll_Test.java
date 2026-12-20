package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class COWArrayList_retainAll_Test {

    /**
     * Model array required by the COWArrayList constructor.
     */
    private static final Integer[] MODEL = new Integer[0];

    /**
     * Instance under test – created fresh for each test method.
     */
    private COWArrayList<Integer> cowList;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh list for every test guarantees isolation.
        cowList = new COWArrayList<>(MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        cowList = null;
    }

    /**
     * Provider for the basic functionality test cases.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// case: remove "a"
        arguments(Arrays.asList("a", "b", "c"), Arrays.asList("b", "c"), true, false, "remove \"a\" – list changes, fresh becomes false"), // case: no change (identical collection)
        arguments(Arrays.asList("a", "b", "c"), Arrays.asList("a", "b", "c"), false, false, "identical collection – no change, fresh becomes false"), // case: empty collection clears the list
        arguments(Arrays.asList("x", "y"), Collections.emptyList(), true, false, "empty collection – list cleared, fresh becomes false"), // case: null argument throws NPE
        arguments(Arrays.asList("p", "q"), null, null, true, "null collection – expect NullPointerException"));
    }

    /**
     * Provider for the superset test case.
     */
    private static Stream<Arguments> supersetProvider() {
        return Stream.of(arguments(Arrays.asList("a", "b"), Arrays.asList("a", "b", "c"), false, "superset collection – no change, fresh becomes false"));
    }

    /**
     * Verify that {@code retainAll} removes elements that are not present in the
     * supplied collection and returns {@code true} because the list was modified.
     */
    @Test
    void retainAllRemovesElements() {
        // given
        cowList.add(1);
        cowList.add(2);
        cowList.add(3);
        // 1 should be removed
        Collection<Integer> toKeep = Arrays.asList(2, 3, 4);
        // when
        boolean changed = cowList.retainAll(toKeep);
        // then
        assertTrue(changed, "retainAll should report that the list was modified");
        assertEquals(2, cowList.size(), "List size should reflect removed elements");
        assertTrue(cowList.contains(2));
        assertTrue(cowList.contains(3));
        assertFalse(cowList.contains(1));
    }

    /**
     * Verify that {@code retainAll} returns {@code false} when the supplied
     * collection already contains all elements of the list (i.e. no modification).
     */
    @Test
    void retainAllNoChangeReturnsFalse() {
        // given
        cowList.add(10);
        cowList.add(20);
        Collection<Integer> superset = Arrays.asList(5, 10, 20, 30);
        // when
        boolean changed = cowList.retainAll(superset);
        // then
        assertFalse(changed, "retainAll should report no modification when all elements are retained");
        assertEquals(2, cowList.size(), "List size must stay unchanged");
        assertTrue(cowList.containsAll(Arrays.asList(10, 20)));
    }

    /**
     * Verify that retaining against an empty collection clears the list and
     * returns {@code true} if the list was non‑empty.
     */
    @Test
    void retainAllWithEmptyCollectionClearsList() {
        // given
        cowList.add(42);
        cowList.add(99);
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean changed = cowList.retainAll(empty);
        // then
        assertTrue(changed, "retainAll should report a change when the list becomes empty");
        assertTrue(cowList.isEmpty(), "List should be empty after retaining with an empty collection");
    }

    /**
     * Verify that calling {@code retainAll} on an already empty list returns
     * {@code false} (no modification) and leaves the list empty.
     */
    @Test
    void retainAllOnEmptyListReturnsFalse() {
        // given – the list is freshly created and therefore empty
        Collection<Integer> any = Arrays.asList(1, 2, 3);
        // when
        boolean changed = cowList.retainAll(any);
        // then
        assertFalse(changed, "retainAll on an empty list should report no change");
        assertTrue(cowList.isEmpty(), "List must remain empty");
    }

    /**
     * Basic functionality scenarios taken from the supplied JSON:
     * <ul>
     *   <li>remove a single element</li>
     *   <li>no change when collections are equal</li>
     *   <li>clearing the list with an empty collection</li>
     *   <li>propagation of {@link NullPointerException} when {@code null} is passed</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("basicFunctionalityProvider")
    void retainAllBasicFunctionality(List<String> initial, Collection<String> col, Boolean expectedResult, boolean expectException, String description) throws Exception {
        // -----------------------------------------------------------------
        // 1. create a fresh COWArrayList<String> and populate it
        // -----------------------------------------------------------------
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        for (String s : initial) {
            list.add(s);
        }
        // -----------------------------------------------------------------
        // 2. Force the internal 'fresh' flag to true so we can verify that
        //    retainAll flips it to false (markAsStale).
        // -----------------------------------------------------------------
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        // simulate a "fresh" state before modification
        fresh.set(true);
        // -----------------------------------------------------------------
        // 3. Execute retainAll and assert the expected outcome
        // -----------------------------------------------------------------
        if (expectException) {
            assertThrows(NullPointerException.class, () -> list.retainAll(col), "retainAll should propagate NullPointerException when null is supplied");
            // even on exception the list should be considered stale
            assertFalse(fresh.get(), "fresh flag must be false after exception");
        } else {
            boolean changed = list.retainAll(col);
            assertEquals(expectedResult, changed, "retainAll returned unexpected modification flag");
            // The list must be marked as stale
            assertFalse(fresh.get(), "fresh flag must be false after retainAll");
            // Additional behavioural checks
            if (col != null) {
                // After retainAll the list should contain exactly the intersection
                Set<String> expected = new HashSet<>(initial);
                expected.retainAll(col);
                assertEquals(expected.size(), list.size(), "List size after retainAll does not match expected intersection size");
                for (String e : expected) {
                    assertTrue(list.contains(e), "List should still contain element: " + e);
                }
            }
        }
    }

    /**
     * Superset scenario from the JSON: the supplied collection contains all
     * elements of the list (and possibly more). The list must stay unchanged,
     * {@code retainAll} returns {@code false}, and the list is marked as stale.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("supersetProvider")
    void retainAllSupersetScenario(List<String> initial, Collection<String> col, Boolean expectedResult, String description) throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        initial.forEach(list::add);
        // set fresh to true before invoking retainAll
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        fresh.set(true);
        boolean changed = list.retainAll(col);
        assertEquals(expectedResult, changed, "retainAll returned unexpected modification flag for superset case");
        assertFalse(fresh.get(), "fresh flag must be false after retainAll");
        // verify that the original elements are still present
        for (String s : initial) {
            assertTrue(list.contains(s), "List should still contain element: " + s);
        }
    }
}
