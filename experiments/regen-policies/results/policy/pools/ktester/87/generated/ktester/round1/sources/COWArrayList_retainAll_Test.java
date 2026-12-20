package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_retainAll_Test {

    private COWArrayList<Integer> cowaList;

    private Integer[] model = new Integer[0];

    /**
     * Container for a single test scenario.
     */
    private static class RetainAllScenario {

        // Elements present before retainAll
        final List<Integer> initialList;

        // Collection passed to retainAll (null allowed)
        final Collection<Integer> toRetain;

        // Expected boolean result from retainAll
        final boolean expectChange;

        // Expected list content after retainAll
        final List<Integer> expectedList;

        // true if NPE is expected
        final boolean expectException;

        // true if we must verify fresh flag becomes false
        final boolean checkFreshFlag;

        RetainAllScenario(List<Integer> initialList, Collection<Integer> toRetain, boolean expectChange, List<Integer> expectedList, boolean expectException, boolean checkFreshFlag) {
            this.initialList = initialList;
            this.toRetain = toRetain;
            this.expectChange = expectChange;
            this.expectedList = expectedList;
            this.expectException = expectException;
            this.checkFreshFlag = checkFreshFlag;
        }

        @Override
        public String toString() {
            return "Scenario{" + "initial=" + initialList + ", retain=" + toRetain + ", expectChange=" + expectChange + ", expected=" + expectedList + ", expectException=" + expectException + ", checkFreshFlag=" + checkFreshFlag + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        cowaList = new COWArrayList<>(model);
    }

    /**
     * Supplies all scenarios described in the JSON document.
     */
    private static Stream<RetainAllScenario> retainAllProvider() {
        return Stream.of(// 1. Retain a subset – list changes, returns true
        new RetainAllScenario(// ["a","b","c","d"] represented as ints
        Arrays.asList(1, 2, 3, 4), // ["a","c"] -> keep 2 and 3
        Arrays.asList(2, 3), true, Arrays.asList(2, 3), false, false), // 2. Identical collection – no change, returns false
        new RetainAllScenario(// ["x","y"]
        Arrays.asList(24, 25), // same collection
        Arrays.asList(24, 25), false, Arrays.asList(24, 25), false, false), // 3. Empty collection – clears list, returns true
        new RetainAllScenario(// ["a","b"]
        Arrays.asList(5, 6), Collections.emptyList(), true, Collections.emptyList(), false, false), // 4. Already empty list – retain empty, returns false
        new RetainAllScenario(Collections.emptyList(), Collections.emptyList(), false, Collections.emptyList(), false, false), // 5. Null collection – should throw NPE
        new RetainAllScenario(Arrays.asList(1), null, // value ignored
        false, // value ignored
        null, true, false), // 6. Collection containing only null – list should end up with a single null
        new RetainAllScenario(// list contains a null and other ints
        Arrays.asList(null, 7, 8), Collections.singletonList(null), true, Collections.singletonList(null), false, false), // 7. Duplicate entries in collection – retain all occurrences of "a"
        new RetainAllScenario(// ["a","b","a"] -> represented as 9,10,9
        Arrays.asList(9, 10, 9), // ["a","a"]
        Arrays.asList(9, 9), true, Arrays.asList(9, 9), false, false), // 8. Verify fresh flag becomes false after retainAll
        new RetainAllScenario(// ["m","n"]
        Arrays.asList(11, 12), // identical collection
        Arrays.asList(11, 12), false, Arrays.asList(11, 12), false, true));
    }

    @Test
    void retainAllRemovesElementsNotInCollection() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        Collection<Integer> toRetain = Arrays.asList(2, 3);
        // when
        boolean changed = cowaList.retainAll(toRetain);
        // then
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertEquals(2, cowaList.size(), "List size should be 2 after retainAll");
        assertTrue(cowaList.contains(2));
        assertTrue(cowaList.contains(3));
        assertFalse(cowaList.contains(1));
    }

    @Test
    void retainAllNoChangeReturnsFalse() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        Collection<Integer> superset = Arrays.asList(1, 2, 3);
        // when
        boolean changed = cowaList.retainAll(superset);
        // then
        assertFalse(changed, "retainAll should return false when the list is unchanged");
        assertEquals(2, cowaList.size(), "List size should remain unchanged");
        assertTrue(cowaList.containsAll(Arrays.asList(1, 2)));
    }

    @Test
    void retainAllWithEmptyCollectionClearsList() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean changed = cowaList.retainAll(empty);
        // then
        assertTrue(changed, "retainAll should report a change when the list becomes empty");
        assertTrue(cowaList.isEmpty(), "List should be empty after retaining an empty collection");
    }

    @Test
    void retainAllNullCollectionThrowsNPE() {
        // given
        cowaList.add(1);
        // when / then
        assertThrows(NullPointerException.class, () -> cowaList.retainAll(null), "retainAll should throw NullPointerException when passed a null collection");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("retainAllProvider")
    void retainAllParameterized(RetainAllScenario scenario) {
        // -------------------------------------------------
        // 1️⃣  Initialise the list with the provided elements
        // -------------------------------------------------
        scenario.initialList.forEach(cowaList::add);
        // -------------------------------------------------
        // 2️⃣  If the test wants to verify the fresh flag, set it to true first.
        // -------------------------------------------------
        if (scenario.checkFreshFlag) {
            cowaList.fresh.set(true);
        }
        // -------------------------------------------------
        // 3️⃣  Execute retainAll and capture result / exception
        // -------------------------------------------------
        if (scenario.expectException) {
            assertThrows(NullPointerException.class, () -> cowaList.retainAll(scenario.toRetain), "Expected NullPointerException for null collection");
            // No further assertions for exception case
            return;
        }
        boolean changed = cowaList.retainAll(scenario.toRetain);
        // -------------------------------------------------
        // 4️⃣  Verify the boolean result
        // -------------------------------------------------
        assertEquals(scenario.expectChange, changed, "retainAll returned unexpected change flag");
        // -------------------------------------------------
        // 5️⃣  Verify the final content of the list (order matters for CopyOnWriteArrayList)
        // -------------------------------------------------
        List<Integer> actual = new ArrayList<>();
        for (int i = 0; i < cowaList.size(); i++) {
            actual.add(cowaList.get(i));
        }
        assertEquals(scenario.expectedList, actual, "List content after retainAll does not match expected");
        // -------------------------------------------------
        // 6️⃣  If requested, ensure the internal fresh flag is false (stale)
        // -------------------------------------------------
        if (scenario.checkFreshFlag) {
            assertFalse(cowaList.fresh.get(), "fresh flag should be false (stale) after retainAll");
        }
    }
}
