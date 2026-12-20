package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_clearAllFilters_Test {

    private FilterAttachableImpl<String> filterAttachable;

    @Mock
    private Filter<String> mockFilter1;

    @Mock
    private Filter<String> mockFilter2;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        filterAttachable = new FilterAttachableImpl<>();
    }

    @Test
    void clearAllFilters_RemovesAllAttachedFilters() {
        // given: two filters are attached
        filterAttachable.addFilter(mockFilter1);
        filterAttachable.addFilter(mockFilter2);
        List<Filter<String>> beforeClear = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, beforeClear.size(), "Pre‑condition: there should be two filters attached");
        // when: clearAllFilters is invoked
        filterAttachable.clearAllFilters();
        // then: the internal filter list should be empty
        List<Filter<String>> afterClear = filterAttachable.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "All filters should have been removed after clearAllFilters");
    }

    @Test
    @DisplayName("clearAllFilters on a fresh instance leaves the list empty")
    void clearAllFilters_OnFreshInstance_LeavesListEmpty() {
        // when: clearAllFilters is called on a newly created instance
        filterAttachable.clearAllFilters();
        // then: the internal filter list must be empty
        List<Filter<String>> afterClear = filterAttachable.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "Calling clearAllFilters on a fresh instance should result in an empty filter list");
    }

    @Test
    @DisplayName("clearAllFilters removes all previously attached filters")
    void clearAllFilters_WithMultipleFilters_EmptiesList() {
        // given: three distinct filters are attached
        Filter<String> filterA = mock(Filter.class);
        Filter<String> filterB = mock(Filter.class);
        Filter<String> filterC = mock(Filter.class);
        filterAttachable.addFilter(filterA);
        filterAttachable.addFilter(filterB);
        filterAttachable.addFilter(filterC);
        assertEquals(3, filterAttachable.getCopyOfAttachedFiltersList().size(), "Pre‑condition: three filters should be attached");
        // when: clearAllFilters is invoked
        filterAttachable.clearAllFilters();
        // then: the list must be empty
        assertTrue(filterAttachable.getCopyOfAttachedFiltersList().isEmpty(), "All filters should have been removed after clearAllFilters");
    }

    @Test
    @DisplayName("clearAllFilters is idempotent when called twice on an empty list")
    void clearAllFilters_IdempotentWhenCalledTwiceOnEmptyList() {
        // when: clearAllFilters is called twice consecutively on a fresh instance
        filterAttachable.clearAllFilters();
        filterAttachable.clearAllFilters();
        // then: the internal list remains empty
        assertTrue(filterAttachable.getCopyOfAttachedFiltersList().isEmpty(), "Calling clearAllFilters repeatedly on an empty list should keep it empty");
    }

    @Test
    @DisplayName("clearAllFilters fully resets the list – only newly added filters remain")
    void clearAllFilters_AddNewAfterClear_OnlyNewFiltersPresent() {
        // given: two filters are attached
        filterAttachable.addFilter(mockFilter1);
        filterAttachable.addFilter(mockFilter2);
        assertEquals(2, filterAttachable.getCopyOfAttachedFiltersList().size(), "Pre‑condition: two filters should be attached");
        // when: clearAllFilters is called and a new filter is added afterwards
        filterAttachable.clearAllFilters();
        Filter<String> newFilter = mock(Filter.class);
        filterAttachable.addFilter(newFilter);
        // then: only the newly added filter should be present
        List<Filter<String>> after = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(1, after.size(), "Exactly one filter should remain after re‑adding");
        assertSame(newFilter, after.get(0), "The remaining filter must be the one added after clearAllFilters");
    }

    @Test
    @DisplayName("previously obtained copy of attached filters remains unchanged after clearAllFilters")
    void clearAllFilters_CopyIsolation_SnapshotUnaffected() {
        // given: two filters attached and a snapshot taken
        filterAttachable.addFilter(mockFilter1);
        filterAttachable.addFilter(mockFilter2);
        List<Filter<String>> snapshot = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, snapshot.size(), "Snapshot should contain two filters");
        // when: clearAllFilters clears the internal list
        filterAttachable.clearAllFilters();
        // then: the snapshot must still report size 2 (no mutation)
        assertEquals(2, snapshot.size(), "The snapshot obtained before clearing must retain its original size");
        // and the current list must be empty
        assertTrue(filterAttachable.getCopyOfAttachedFiltersList().isEmpty(), "Internal list should be empty after clearAllFilters");
    }

    @Test
    @DisplayName("clearAllFilters works correctly after attaching 1,000 filters")
    void clearAllFilters_LargeFilterSet_EmptiesList() {
        // given: 1,000 mock filters are added
        final int COUNT = 1_000;
        for (int i = 0; i < COUNT; i++) {
            Filter<String> f = mock(Filter.class);
            filterAttachable.addFilter(f);
        }
        assertEquals(COUNT, filterAttachable.getCopyOfAttachedFiltersList().size(), "Pre‑condition: 1,000 filters should be attached");
        // when: clearAllFilters is invoked
        filterAttachable.clearAllFilters();
        // then: the list must be empty
        assertTrue(filterAttachable.getCopyOfAttachedFiltersList().isEmpty(), "After clearing a large filter set, the internal list should be empty");
    }

    @Test
    @DisplayName("clearAllFilters on one instance does not affect another independent instance")
    void clearAllFilters_IndependentInstances_DoNotInterfere() {
        // instance A with three filters
        FilterAttachableImpl<String> instanceA = new FilterAttachableImpl<>();
        instanceA.addFilter(mock(Filter.class));
        instanceA.addFilter(mock(Filter.class));
        instanceA.addFilter(mock(Filter.class));
        // instance B with no filters
        FilterAttachableImpl<String> instanceB = new FilterAttachableImpl<>();
        // when: clearAllFilters is called on instance A only
        instanceA.clearAllFilters();
        // then: A's list is empty, B's list remains empty (unchanged)
        assertTrue(instanceA.getCopyOfAttachedFiltersList().isEmpty(), "Instance A should have an empty filter list after clearAllFilters");
        assertTrue(instanceB.getCopyOfAttachedFiltersList().isEmpty(), "Instance B should remain unaffected and stay empty");
    }

    @Test
    @DisplayName("getFilterChainDecision returns NEUTRAL after all filters have been cleared")
    void clearAllFilters_FilterChainDecisionResetsToNeutral() {
        // given: a filter that always returns DENY
        when(mockFilter1.decide(any())).thenReturn(FilterReply.DENY);
        filterAttachable.addFilter(mockFilter1);
        // when: decision is queried before clearing
        FilterReply beforeClear = filterAttachable.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.DENY, beforeClear, "Pre‑condition: the attached filter should cause a DENY decision");
        // and: clearAllFilters is called
        filterAttachable.clearAllFilters();
        // then: with no filters the decision must be NEUTRAL
        FilterReply afterClear = filterAttachable.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.NEUTRAL, afterClear, "After clearing all filters the chain decision should default to NEUTRAL");
    }

    @Test
    @DisplayName("multiple clearAllFilters calls after re‑adding filters always result in an empty list")
    void clearAllFilters_IdempotentAfterReaddingFilters() {
        // Step 1: add three filters and clear
        filterAttachable.addFilter(mock(Filter.class));
        filterAttachable.addFilter(mock(Filter.class));
        filterAttachable.addFilter(mock(Filter.class));
        filterAttachable.clearAllFilters();
        assertTrue(filterAttachable.getCopyOfAttachedFiltersList().isEmpty(), "List should be empty after first clear");
        // Step 2: add two new filters
        filterAttachable.addFilter(mock(Filter.class));
        filterAttachable.addFilter(mock(Filter.class));
        assertEquals(2, filterAttachable.getCopyOfAttachedFiltersList().size(), "Two filters should be present after re‑adding");
        // Step 3: invoke clearAllFilters twice consecutively
        filterAttachable.clearAllFilters();
        assertTrue(filterAttachable.getCopyOfAttachedFiltersList().isEmpty(), "List should be empty after first clear in the second phase");
        filterAttachable.clearAllFilters();
        assertTrue(filterAttachable.getCopyOfAttachedFiltersList().isEmpty(), "List should remain empty after second clear in the second phase");
    }
}
