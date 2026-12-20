package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StatusBase_remove_Test {

    private InfoStatus parentStatus;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh parent status for each test
        parentStatus = new InfoStatus("parent", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        parentStatus = null;
    }

    private static Stream<Arguments> provideNullChildrenListCases() {
        return Stream.of(Arguments.of(new InfoStatus("any", null), false));
    }

    private static Stream<Arguments> provideContainsStatusCases() {
        return Stream.of(Arguments.of(new InfoStatus("msg", null), true));
    }

    private static Stream<Arguments> provideMissingStatusCases() {
        return Stream.of(Arguments.of(new InfoStatus("msg", null), false));
    }

    private static Stream<Arguments> provideNullArgumentCases() {
        return Stream.of(Arguments.of(false));
    }

    private static Stream<Arguments> provideMultipleEntriesCases() {
        return Stream.of(Arguments.of(new ErrorStatus("target", null), true));
    }

    private static Stream<Arguments> provideDuplicateEntriesCases() {
        // use InfoStatus as a stand‑in for a duplicate‑level status
        return Stream.of(Arguments.of(new InfoStatus("dup", null), true));
    }

    @Test
    void removeExistingChild_returnsTrueAndRemovesIt() {
        // given
        ErrorStatus child = new ErrorStatus("error", this);
        parentStatus.add(child);
        // when
        boolean result = parentStatus.remove(child);
        // then
        assertTrue(result, "remove should return true for an existing direct child");
        Iterator<Status> it = parentStatus.iterator();
        assertFalse(it.hasNext(), "iterator should be empty after removal");
        assertFalse(parentStatus.hasChildren(), "hasChildren should be false after removal");
    }

    @Test
    void removeNull_returnsFalse() {
        // given
        ErrorStatus child = new ErrorStatus("error", this);
        parentStatus.add(child);
        // when
        boolean result = parentStatus.remove(null);
        // then
        assertFalse(result, "remove should return false when null is passed");
        // ensure original child is still present
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "original child should still be present");
        assertEquals(child, it.next(), "the existing child should be unchanged");
    }

    @Test
    void removeWhenNoChildren_returnsFalse() {
        // parentStatus has no children at this point
        // when
        boolean result = parentStatus.remove(new ErrorStatus("nonexistent", this));
        // then
        assertFalse(result, "remove should return false when there are no children");
        assertFalse(parentStatus.hasChildren(), "hasChildren should remain false");
    }

    @Test
    void removeNonDirectChild_returnsFalseAndLeavesStructureIntact() {
        // given a two‑level hierarchy
        WarnStatus intermediate = new WarnStatus("warn", this);
        ErrorStatus deepChild = new ErrorStatus("deepError", this);
        parentStatus.add(intermediate);
        // deepChild is not a direct child of parentStatus
        intermediate.add(deepChild);
        // when
        boolean result = parentStatus.remove(deepChild);
        // then
        assertFalse(result, "remove should return false for a non‑direct child");
        // parent still has its direct child
        assertTrue(parentStatus.hasChildren(), "parent should still report having children");
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "iterator should still contain the direct child");
        assertEquals(intermediate, it.next(), "the direct child should be unchanged");
        // deep child should still be reachable through intermediate
        assertTrue(intermediate.hasChildren(), "intermediate should still have its child");
    }

    /**
     * 1. childrenList is null – remove should immediately return false **
     */
    @ParameterizedTest(name = "{index} => statusToRemove={0}, expected={1}")
    @MethodSource("provideNullChildrenListCases")
    void remove_whenChildrenListIsNull(Status statusToRemove, boolean expected) {
        // force the internal list to be null
        parentStatus.childrenList = null;
        boolean result = parentStatus.remove(statusToRemove);
        assertEquals(expected, result, "remove should return false when childrenList is null");
    }

    /**
     * 2. childrenList contains the status – removal succeeds **
     */
    @ParameterizedTest(name = "{index} => statusToRemove={0}, expected={1}")
    @MethodSource("provideContainsStatusCases")
    void remove_whenChildrenListContainsStatus(Status statusToRemove, boolean expected) {
        // add an *equal* status (using the same instance for simplicity)
        parentStatus.add(statusToRemove);
        boolean result = parentStatus.remove(statusToRemove);
        assertEquals(expected, result, "remove should return true when the status is present");
        assertFalse(parentStatus.hasChildren(), "children list should be empty after successful removal");
    }

    /**
     * 3. childrenList does NOT contain the status – removal fails **
     */
    @ParameterizedTest(name = "{index} => statusToRemove={0}, expected={1}")
    @MethodSource("provideMissingStatusCases")
    void remove_whenChildrenListDoesNotContainStatus(Status statusToRemove, boolean expected) {
        // add a different status so the list does NOT contain statusToRemove
        parentStatus.add(new WarnStatus("different", null));
        boolean result = parentStatus.remove(statusToRemove);
        assertEquals(expected, result, "remove should return false when the status is absent");
        assertTrue(parentStatus.hasChildren(), "original child should still be present");
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "iterator should still contain the existing child");
        assertEquals(StatusBase.WARN, it.next().getLevel(), "the remaining child should be the one we added");
    }

    /**
     * 4. remove with null argument – should return false **
     */
    @ParameterizedTest(name = "{index} => expected={0}")
    @MethodSource("provideNullArgumentCases")
    void remove_withNullArgument_returnsFalse(boolean expected) {
        // add a regular child so that the list is non‑null
        parentStatus.add(new ErrorStatus("error", null));
        boolean result = parentStatus.remove(null);
        assertEquals(expected, result, "remove(null) should return false");
        // ensure the existing child is untouched
        assertTrue(parentStatus.hasChildren(), "existing child should remain after null removal attempt");
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "iterator should still contain the original child");
        assertEquals(StatusBase.ERROR, it.next().getLevel(), "the remaining child should be the one we added");
    }

    /**
     * 5. childrenList has multiple entries – only the matching one is removed **
     */
    @ParameterizedTest(name = "{index} => target={0}, expected={1}")
    @MethodSource("provideMultipleEntriesCases")
    void remove_whenMultipleEntriesAndTargetRemoved(Status target, boolean expected) {
        // populate list with three distinct children
        InfoStatus first = new InfoStatus("first", null);
        // this will be the target
        ErrorStatus second = new ErrorStatus("target", null);
        WarnStatus third = new WarnStatus("third", null);
        parentStatus.add(first);
        parentStatus.add(second);
        parentStatus.add(third);
        // attempt removal of the supplied target (which equals 'second')
        boolean result = parentStatus.remove(target);
        assertEquals(expected, result, "remove should return true when the target is present");
        // verify that only the target disappeared
        List<Integer> remainingLevels = new ArrayList<>();
        parentStatus.iterator().forEachRemaining(s -> remainingLevels.add(s.getLevel()));
        assertEquals(2, remainingLevels.size(), "exactly one element should have been removed");
        assertTrue(remainingLevels.contains(StatusBase.INFO), "InfoStatus should remain");
        assertTrue(remainingLevels.contains(StatusBase.WARN), "WarnStatus should remain");
        assertFalse(remainingLevels.contains(StatusBase.ERROR), "ErrorStatus (target) should be gone");
    }

    /**
     * 6. childrenList contains duplicate equal objects – only one is removed **
     */
    @ParameterizedTest(name = "{index} => duplicate={0}, expected={1}")
    @MethodSource("provideDuplicateEntriesCases")
    void remove_whenDuplicateEntriesPresent(Status duplicate, boolean expected) {
        // add two equal statuses (same level, message and origin)
        InfoStatus first = new InfoStatus("dup", null);
        InfoStatus second = new InfoStatus("dup", null);
        parentStatus.add(first);
        parentStatus.add(second);
        // remove one of them (using a new but equal instance)
        boolean result = parentStatus.remove(duplicate);
        assertEquals(expected, result, "remove should return true when a duplicate is present");
        // after removal exactly one duplicate should stay
        List<Status> remaining = new ArrayList<>();
        parentStatus.iterator().forEachRemaining(remaining::add);
        assertEquals(1, remaining.size(), "one duplicate should remain after removal");
        Status remainingStatus = remaining.get(0);
        assertEquals(StatusBase.INFO, remainingStatus.getLevel(), "remaining status should be INFO level");
        assertEquals("dup", remainingStatus.getMessage(), "remaining status should have the original message");
    }
}
