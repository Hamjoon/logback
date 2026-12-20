package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_addFilter_Test {

    /**
     * Instance of the class under test.
     */
    private FilterAttachableImpl<String> filterAttachable;

    /**
     * A mock filter that will be added to the attachable.
     */
    @Mock
    private Filter<String> mockFilter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        filterAttachable = new FilterAttachableImpl<>();
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        Filter<String> f1 = mock(Filter.class);
        Filter<String> f2 = mock(Filter.class);
        Filter<String> f3 = mock(Filter.class);
        return Stream.of(// 1) single non‑null filter
        Arguments.of("Adding a single non‑null filter", List.of(f1), List.of(f1)), // 2) two filters sequentially
        Arguments.of("Adding two filters sequentially", List.of(f1, f2), List.of(f1, f2)), // 3) null filter
        Arguments.of("Adding a null filter", List.of((Filter<String>) null), List.of((Filter<String>) null)), // 4) mix of non‑null and null
        Arguments.of("Mixing null and non‑null filters", List.of(f1, null, f2), List.of(f1, null, f2)));
    }

    @Test
    void addFilter_shouldAppendFilterToInternalList() {
        // GIVEN – the attachable is empty
        List<Filter<String>> before = filterAttachable.getCopyOfAttachedFiltersList();
        assertTrue(before.isEmpty(), "Filter list should be empty before adding a filter");
        // WHEN – a filter is added
        filterAttachable.addFilter(mockFilter);
        // THEN – the filter list contains exactly the added filter
        List<Filter<String>> after = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(1, after.size(), "Filter list should contain exactly one filter after addition");
        assertSame(mockFilter, after.get(0), "The filter in the list should be the one that was added");
    }

    @Test
    void addFilter_multipleCalls_shouldAccumulateFiltersInOrder() {
        // GIVEN
        // first mock injected by Mockito
        Filter<String> first = mockFilter;
        @SuppressWarnings("unchecked")
        Filter<String> second = mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<String> third = mock(Filter.class);
        // WHEN
        filterAttachable.addFilter(first);
        filterAttachable.addFilter(second);
        filterAttachable.addFilter(third);
        // THEN
        List<Filter<String>> list = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(3, list.size(), "Three filters should have been added");
        assertSame(first, list.get(0), "First filter should be at index 0");
        assertSame(second, list.get(1), "Second filter should be at index 1");
        assertSame(third, list.get(2), "Third filter should be at index 2");
    }

    @Test
    void addFilter_nullFilter_shouldAllowNullEntry() {
        // The current implementation does not guard against null, so the test documents that behaviour.
        // GIVEN – a null filter
        Filter<String> nullFilter = null;
        // WHEN
        filterAttachable.addFilter(nullFilter);
        // THEN – the internal list contains a null element
        List<Filter<String>> list = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "List should contain one element");
        assertNull(list.get(0), "The element should be null");
    }

    /**
     * Basic functionality – single and multiple additions, including nulls.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void addFilter_basicFunctionality(String description, List<Filter<String>> filtersToAdd, List<Filter<String>> expectedOrder) {
        // WHEN – add each filter in the supplied order
        filtersToAdd.forEach(filterAttachable::addFilter);
        // THEN – snapshot the list and verify size & order
        List<Filter<String>> actual = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(expectedOrder.size(), actual.size(), "Expected list size does not match actual size");
        assertIterableEquals(expectedOrder, actual, "Filters are not stored in the expected order");
    }

    /**
     * Duplicate filter instances – the same object added twice.
     */
    @Test
    void addFilter_duplicateFilterInstances() {
        // GIVEN – a single mock that will be added twice
        Filter<String> duplicate = mock(Filter.class);
        // WHEN
        filterAttachable.addFilter(duplicate);
        filterAttachable.addFilter(duplicate);
        // THEN – list size 2 and both entries reference the same instance
        List<Filter<String>> list = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, list.size(), "List should contain two entries");
        assertSame(duplicate, list.get(0), "First entry should be the duplicate instance");
        assertSame(duplicate, list.get(1), "Second entry should be the same duplicate instance");
    }

    /**
     * Verify that {@code clearAllFilters()} truly empties the list before a new addition.
     */
    @Test
    void addFilter_afterClearAllFilters() {
        // GIVEN – add an initial filter
        Filter<String> first = mock(Filter.class);
        filterAttachable.addFilter(first);
        // WHEN – clear and add a second filter
        filterAttachable.clearAllFilters();
        Filter<String> second = mock(Filter.class);
        filterAttachable.addFilter(second);
        // THEN – only the second filter remains
        List<Filter<String>> list = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "List should contain exactly one filter after clear and re‑add");
        assertSame(second, list.get(0), "Remaining filter should be the second one added");
    }

    /**
     * Snapshot isolation – ensure a previously obtained copy is not affected by later adds.
     */
    @Test
    void addFilter_snapshotIsolation() {
        // GIVEN – add an initial filter and capture a snapshot
        Filter<String> initial = mock(Filter.class);
        filterAttachable.addFilter(initial);
        List<Filter<String>> snapshotBefore = filterAttachable.getCopyOfAttachedFiltersList();
        // WHEN – add another filter and capture a second snapshot
        Filter<String> later = mock(Filter.class);
        filterAttachable.addFilter(later);
        List<Filter<String>> snapshotAfter = filterAttachable.getCopyOfAttachedFiltersList();
        // THEN – the first snapshot remains unchanged
        assertEquals(1, snapshotBefore.size(), "Snapshot before should contain exactly one element");
        assertSame(initial, snapshotBefore.get(0), "Snapshot before should contain the initial filter");
        // AND – the second snapshot reflects both filters in order
        assertEquals(2, snapshotAfter.size(), "Snapshot after should contain two elements");
        assertSame(initial, snapshotAfter.get(0), "First element of snapshot after should be the initial filter");
        assertSame(later, snapshotAfter.get(1), "Second element of snapshot after should be the later filter");
    }

    /**
     * Stress test – add 100 distinct filters and verify order and size.
     */
    @Test
    void addFilter_largeNumberOfFilters_boundaryTest() {
        // GIVEN – generate 100 distinct mock filters named Filter0 … Filter99
        List<Filter<String>> generated = new ArrayList<>(100);
        for (int i = 0; i < 100; i++) {
            Filter<String> f = mock(Filter.class, "Filter" + i);
            generated.add(f);
        }
        // WHEN – add them all
        generated.forEach(filterAttachable::addFilter);
        // THEN – verify size and order
        List<Filter<String>> actual = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(100, actual.size(), "Filter list should contain 100 elements");
        assertIterableEquals(generated, actual, "Filters should be stored in insertion order");
        // Additional spot‑check for the last element
        assertSame(generated.get(99), actual.get(99), "The element at index 99 should be Filter99");
    }

    /**
     * Adding a null filter after a clear should behave like adding to a fresh instance.
     */
    @Test
    void addFilter_nullAfterClearAllFilters() {
        // GIVEN – add a non‑null filter, clear, then add null
        Filter<String> nonNull = mock(Filter.class);
        filterAttachable.addFilter(nonNull);
        filterAttachable.clearAllFilters();
        // WHEN – add null
        filterAttachable.addFilter(null);
        // THEN – list size 1 and contains null
        List<Filter<String>> list = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(1, list.size(), "List should contain exactly one element after adding null post‑clear");
        assertNull(list.get(0), "The sole element should be null");
    }
}