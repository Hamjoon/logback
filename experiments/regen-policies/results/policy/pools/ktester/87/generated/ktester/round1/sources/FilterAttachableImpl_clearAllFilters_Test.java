package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterAttachableImpl;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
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
        // Fresh instance for each test
        filterAttachable = new FilterAttachableImpl<>();
        // Populate with a couple of filters – this is the baseline for the
        // original tests. Individual test methods may modify this state.
        filterAttachable.addFilter(mockFilter1);
        filterAttachable.addFilter(mockFilter2);
    }

    @Test
    void clearAllFilters_removesAllAttachedFilters() {
        // GIVEN: two filters have been attached (set up in @BeforeEach)
        List<Filter<String>> beforeClear = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, beforeClear.size(), "Pre‑condition: there should be exactly two filters attached before clearing.");
        // WHEN: clearAllFilters is invoked
        filterAttachable.clearAllFilters();
        // THEN: the internal filter list must be empty
        List<Filter<String>> afterClear = filterAttachable.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "After clearAllFilters the filter list should be empty.");
    }

    @Test
    void clearAllFilters_allowsAddingFiltersAfterClear() {
        // GIVEN: filters are present (setup) and then cleared
        filterAttachable.clearAllFilters();
        assertTrue(filterAttachable.getCopyOfAttachedFiltersList().isEmpty(), "Filter list should be empty after initial clear.");
        // WHEN: a new filter is added after the clear
        filterAttachable.addFilter(mockFilter1);
        // THEN: the list should contain exactly one filter
        List<Filter<String>> afterAdd = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(1, afterAdd.size(), "After adding a filter post‑clear, the list should contain exactly one filter.");
        assertSame(mockFilter1, afterAdd.get(0), "The filter present after adding should be the one that was added.");
    }

    @Test
    void clearAllFilters_onEmptyInstance_leavesListEmpty() {
        // GIVEN: a brand‑new instance with no filters attached
        FilterAttachableImpl<String> emptyAttachable = new FilterAttachableImpl<>();
        // WHEN: clearAllFilters is called
        emptyAttachable.clearAllFilters();
        // THEN: the filter list remains empty
        List<Filter<String>> afterClear = emptyAttachable.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "Calling clearAllFilters on an empty FilterAttachableImpl should leave the list empty.");
    }

    @Test
    void clearAllFilters_afterSingleFilter_makesListEmpty() {
        // GIVEN: a fresh instance with a single filter attached
        FilterAttachableImpl<String> singleAttachable = new FilterAttachableImpl<>();
        singleAttachable.addFilter(mockFilter1);
        assertEquals(1, singleAttachable.getCopyOfAttachedFiltersList().size(), "Pre‑condition: exactly one filter should be attached.");
        // WHEN: clearAllFilters is invoked
        singleAttachable.clearAllFilters();
        // THEN: the filter list should be empty
        List<Filter<String>> afterClear = singleAttachable.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "After clearing a single‑filter list, the filter list should be empty.");
    }

    @Test
    void clearAllFilters_afterThreeFilters_makesListEmpty() {
        // GIVEN: a fresh instance with three distinct mock filters
        FilterAttachableImpl<String> threeAttachable = new FilterAttachableImpl<>();
        Filter<String> mockFilterA = mock(Filter.class);
        Filter<String> mockFilterB = mock(Filter.class);
        Filter<String> mockFilterC = mock(Filter.class);
        threeAttachable.addFilter(mockFilterA);
        threeAttachable.addFilter(mockFilterB);
        threeAttachable.addFilter(mockFilterC);
        assertEquals(3, threeAttachable.getCopyOfAttachedFiltersList().size(), "Pre‑condition: three filters should be attached.");
        // WHEN: clearAllFilters is invoked
        threeAttachable.clearAllFilters();
        // THEN: the internal list must be empty
        List<Filter<String>> afterClear = threeAttachable.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "After clearing three filters, the filter list should be empty.");
    }

    @Test
    void clearAllFilters_allowsAddingNewFilterAfterClear_multipleFilters() {
        // GIVEN: three filters attached and then cleared
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(mockFilter1);
        attachable.addFilter(mockFilter2);
        Filter<String> mockFilter3 = mock(Filter.class);
        attachable.addFilter(mockFilter3);
        assertEquals(3, attachable.getCopyOfAttachedFiltersList().size(), "Pre‑condition: three filters should be attached.");
        attachable.clearAllFilters();
        assertTrue(attachable.getCopyOfAttachedFiltersList().isEmpty(), "Filter list should be empty after clear.");
        // WHEN: a new filter is added after the clear
        attachable.addFilter(mockFilter1);
        // THEN: exactly one filter should be present and it must be the newly added one
        List<Filter<String>> afterAdd = attachable.getCopyOfAttachedFiltersList();
        assertEquals(1, afterAdd.size(), "After adding a filter post‑clear, the list should contain exactly one filter.");
        assertSame(mockFilter1, afterAdd.get(0), "The filter present after adding should be the one that was added.");
    }

    @Test
    void clearAllFilters_resultsInNeutralFilterChainDecision() {
        // GIVEN: a filter that always returns ACCEPT
        when(mockFilter1.decide(any())).thenReturn(FilterReply.ACCEPT);
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<>();
        attachable.addFilter(mockFilter1);
        // Verify that before clearing, the decision is ACCEPT
        FilterReply decisionBeforeClear = attachable.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.ACCEPT, decisionBeforeClear, "Before clearing, the filter chain should return ACCEPT because the attached filter does.");
        // WHEN: the filters are cleared
        attachable.clearAllFilters();
        // THEN: with no filters attached, the decision must be NEUTRAL
        FilterReply decisionAfterClear = attachable.getFilterChainDecision("anyEvent");
        assertEquals(FilterReply.NEUTRAL, decisionAfterClear, "After clearing all filters, the filter chain decision should be NEUTRAL.");
    }
}
