package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_getCopyOfAttachedFiltersList_Test {

    /**
     * Instance under test.
     */
    private FilterAttachableImpl<String> filterAttachable;

    /**
     * Mocked filter used in the tests.
     */
    @Mock
    private Filter<String> mockFilter1;

    @Mock
    private Filter<String> mockFilter2;

    /**
     * Simple concrete {@link Filter} implementation used for identity tests.
     */
    private static class DummyFilter extends Filter<String> {

        private final String name;

        DummyFilter(String name) {
            this.name = name;
        }

        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Mutable filter to verify shallow‑copy semantics.
     */
    private static class DummyMutableFilter extends Filter<String> {

        String mutableState = "initial";

        DummyMutableFilter() {
        }

        @Override
        public FilterReply decide(String event) {
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        filterAttachable = new FilterAttachableImpl<>();
        // Add a couple of filters so we can verify the copy contains them.
        filterAttachable.addFilter(mockFilter1);
        filterAttachable.addFilter(mockFilter2);
    }

    /**
     * Factory that creates a list of {@link DummyFilter}s named “DummyFilter#i”.
     */
    private static List<DummyFilter> createDummyFilters(int count) {
        List<DummyFilter> list = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            list.add(new DummyFilter("DummyFilter#" + i));
        }
        return list;
    }

    /* --------------------------------------------------------------
     * Parameterized test for varying numbers of filters (0,1,3,100)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> filterCountProvider() {
        return Stream.of(Arguments.of(0, Collections.emptyList()), Arguments.of(1, List.of("DummyFilter#1")), Arguments.of(3, List.of("DummyFilter#1", "DummyFilter#2", "DummyFilter#3")), // null signals we will generate 1..100 dynamically
        Arguments.of(100, null));
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsListWithAllAttachedFilters() {
        // When
        List<Filter<String>> copy = filterAttachable.getCopyOfAttachedFiltersList();
        // Then
        assertNotNull(copy, "The returned list should not be null");
        assertEquals(2, copy.size(), "The list should contain exactly the two filters that were added");
        assertTrue(copy.contains(mockFilter1), "The list should contain the first added filter");
        assertTrue(copy.contains(mockFilter2), "The list should contain the second added filter");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsIndependentCopy() {
        // When
        List<Filter<String>> copy = filterAttachable.getCopyOfAttachedFiltersList();
        // Mutate the returned list
        copy.clear();
        // Then the internal state of filterAttachable must remain unchanged
        List<Filter<String>> afterMutation = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, afterMutation.size(), "Modifying the returned list must not affect the internal filter list");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsEmptyListWhenNoFiltersAdded() {
        // Arrange: a fresh instance without any filters
        FilterAttachableImpl<String> emptyAttachable = new FilterAttachableImpl<>();
        // Act
        List<Filter<String>> copy = emptyAttachable.getCopyOfAttachedFiltersList();
        // Assert
        assertNotNull(copy, "Returned list must not be null");
        assertTrue(copy.isEmpty(), "List should be empty when no filters have been added");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsListWithSingleFilter() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        DummyFilter filter = new DummyFilter("DummyFilter#1");
        attachable.addFilter(filter);
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(1, copy.size(), "List size must be 1 after adding a single filter");
        assertSame(filter, copy.get(0), "The filter instance in the copy must be the exact one added");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsListWithThreeFiltersInInsertionOrder() {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        List<DummyFilter> expected = createDummyFilters(3);
        expected.forEach(attachable::addFilter);
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(3, copy.size(), "List size must match the number of added filters");
        for (int i = 0; i < expected.size(); i++) {
            assertSame(expected.get(i), copy.get(i), "Filters must appear in the order they were added");
        }
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsIndependentCopyWhenMutated() {
        // Obtain a copy and mutate it
        List<Filter<String>> copy = filterAttachable.getCopyOfAttachedFiltersList();
        copy.clear();
        // The internal state must stay unchanged
        List<Filter<String>> afterMutation = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, afterMutation.size(), "Clearing the returned list must not affect the internal filter list");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsIndependentCopyWhenAddingElements() {
        List<Filter<String>> copy = filterAttachable.getCopyOfAttachedFiltersList();
        Filter<String> extra = mock(Filter.class);
        // should not affect internal list
        copy.add(extra);
        List<Filter<String>> afterAdd = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, afterAdd.size(), "Adding to the returned list must not affect the internal filter list");
        assertFalse(afterAdd.contains(extra), "Internal list must not contain the newly added element");
    }

    @Test
    void getCopyOfAttachedFiltersList_isMutable() {
        List<Filter<String>> copy = filterAttachable.getCopyOfAttachedFiltersList();
        // add a new mock filter
        Filter<String> newFilter = mock(Filter.class);
        assertDoesNotThrow(() -> copy.add(newFilter), "Returned list should support add()");
        assertTrue(copy.contains(newFilter), "Added filter must be present in the returned list");
        // remove an existing mock filter
        assertDoesNotThrow(() -> copy.remove(mockFilter1), "Returned list should support remove()");
        assertFalse(copy.contains(mockFilter1), "Removed filter must no longer be present");
    }

    @Test
    void getCopyOfAttachedFiltersList_snapshotSemantics() {
        // Snapshot A
        List<Filter<String>> snapshotA = filterAttachable.getCopyOfAttachedFiltersList();
        // Add another filter after snapshot A
        DummyFilter later = new DummyFilter("DummyFilter#later");
        filterAttachable.addFilter(later);
        // Snapshot B
        List<Filter<String>> snapshotB = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, snapshotA.size(), "Snapshot A should reflect the state before the later addition");
        assertFalse(snapshotA.contains(later), "Snapshot A must not contain the later added filter");
        assertEquals(3, snapshotB.size(), "Snapshot B should reflect the state after the later addition");
        assertTrue(snapshotB.contains(later), "Snapshot B must contain the later added filter");
    }

    @Test
    void getCopyOfAttachedFiltersList_twoConsecutiveCallsReturnDistinctInstances() {
        List<Filter<String>> first = filterAttachable.getCopyOfAttachedFiltersList();
        List<Filter<String>> second = filterAttachable.getCopyOfAttachedFiltersList();
        assertNotSame(first, second, "Each call must return a new List instance");
    }

    @Test
    void getCopyOfAttachedFiltersList_copyBeforeModificationRemainsUnchanged() {
        // Obtain snapshot A
        List<Filter<String>> snapshotA = filterAttachable.getCopyOfAttachedFiltersList();
        // Modify internal list
        DummyFilter newFilter = new DummyFilter("DummyFilter#new");
        filterAttachable.addFilter(newFilter);
        // Obtain snapshot B
        List<Filter<String>> snapshotB = filterAttachable.getCopyOfAttachedFiltersList();
        assertFalse(snapshotA.contains(newFilter), "Snapshot A must not contain the filter added after it was taken");
        assertTrue(snapshotB.contains(newFilter), "Snapshot B must contain the newly added filter");
    }

    @Test
    void getCopyOfAttachedFiltersList_isShallowCopy() {
        DummyMutableFilter mutableFilter = new DummyMutableFilter();
        filterAttachable.addFilter(mutableFilter);
        List<Filter<String>> copy = filterAttachable.getCopyOfAttachedFiltersList();
        // Modify the filter's internal mutable field
        mutableFilter.mutableState = "changed";
        // The same instance is present in the copy, so the change must be visible
        DummyMutableFilter fromCopy = (DummyMutableFilter) copy.stream().filter(f -> f == mutableFilter).findFirst().orElseThrow(() -> new AssertionError("Mutable filter not found in copy"));
        assertEquals("changed", fromCopy.mutableState, "The copy must be shallow – modifications to the filter object are visible");
    }

    @Test
    void getCopyOfAttachedFiltersList_handlesLargeNumberOfFilters() {
        FilterAttachableImpl<String> largeAttachable = new FilterAttachableImpl<>();
        List<DummyFilter> manyFilters = createDummyFilters(100);
        manyFilters.forEach(largeAttachable::addFilter);
        List<Filter<String>> copy = largeAttachable.getCopyOfAttachedFiltersList();
        assertEquals(100, copy.size(), "Returned list must contain 100 filters");
        for (int i = 0; i < 100; i++) {
            assertSame(manyFilters.get(i), copy.get(i), "Insertion order must be preserved for element #" + (i + 1));
        }
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsArrayListNotCOWArrayList() {
        List<Filter<String>> copy = filterAttachable.getCopyOfAttachedFiltersList();
        assertTrue(copy instanceof ArrayList, "The method must return an instance of java.util.ArrayList");
        // Defensive check – it must not be the internal COWArrayList type
        assertFalse(copy.getClass().getName().contains("COWArrayList"), "Returned list should not be a COWArrayList");
    }

    @Test
    void getCopyOfAttachedFiltersList_reflectsClearAllFilters() {
        // Ensure there are filters initially
        assertFalse(filterAttachable.getCopyOfAttachedFiltersList().isEmpty(), "Pre‑condition: attachable should contain filters before clearing");
        // Clear internal list
        filterAttachable.clearAllFilters();
        List<Filter<String>> afterClear = filterAttachable.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "After clearAllFilters() the returned list must be empty");
    }

    @ParameterizedTest(name = "getCopyOfAttachedFiltersList with {0} filters")
    @MethodSource("filterCountProvider")
    void getCopyOfAttachedFiltersList_variousCounts(int count, List<String> expectedNames) {
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        List<DummyFilter> added = new ArrayList<>();
        if (count == 100) {
            added = createDummyFilters(100);
        } else {
            for (int i = 1; i <= count; i++) {
                added.add(new DummyFilter("DummyFilter#" + i));
            }
        }
        added.forEach(attachable::addFilter);
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(count, copy.size(), "Returned list size must match the number of added filters");
        for (int i = 0; i < count; i++) {
            assertSame(added.get(i), copy.get(i), "Filter at index " + i + " must be the same instance that was added");
        }
    }
}