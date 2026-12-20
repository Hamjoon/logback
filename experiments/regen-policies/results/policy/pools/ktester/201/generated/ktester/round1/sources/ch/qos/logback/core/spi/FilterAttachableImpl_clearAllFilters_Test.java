package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_clearAllFilters_Test {

    private FilterAttachableImpl<String> filterAttachable;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        filterAttachable = new FilterAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        filterAttachable = null;
    }

    @Test
    void clearAllFilters_removesAllPreviouslyAddedFilters() {
        // given: a FilterAttachableImpl with one attached filter
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = mock(Filter.class);
        filterAttachable.addFilter(mockFilter);
        List<Filter<String>> beforeClear = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(1, beforeClear.size(), "Pre‑condition: there should be exactly one filter attached");
        // when: clearAllFilters is invoked
        filterAttachable.clearAllFilters();
        // then: the attached‑filters list must be empty
        List<Filter<String>> afterClear = filterAttachable.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "All filters should have been removed after clearAllFilters()");
    }

    /**
     * Parameterized test that checks the behaviour of {@code clearAllFilters()}
     * when the filter list starts with 0, 1 or 2 filters.
     *
     * @param initialCount number of filters to add before clearing
     */
    @ParameterizedTest(name = "clearAllFilters with {0} initial filter(s)")
    @ValueSource(ints = { 0, 1, 2 })
    void clearAllFilters_behaviourWithVariousInitialFilters(int initialCount) {
        // given: a fresh FilterAttachableImpl with {@code initialCount} filters attached
        for (int i = 0; i < initialCount; i++) {
            @SuppressWarnings("unchecked")
            Filter<String> mockFilter = mock(Filter.class);
            filterAttachable.addFilter(mockFilter);
        }
        List<Filter<String>> beforeClear = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(initialCount, beforeClear.size(), "Pre‑condition: expected " + initialCount + " filter(s) attached");
        // when: clearAllFilters is called
        filterAttachable.clearAllFilters();
        // then: the internal list must be empty regardless of the initial size
        List<Filter<String>> afterClear = filterAttachable.getCopyOfAttachedFiltersList();
        assertTrue(afterClear.isEmpty(), "After clearAllFilters the filter list should be empty");
    }

    /**
     * Ensures that the copy‑on‑write semantics are honoured:
     * a previously obtained copy must remain unchanged after the underlying list is cleared.
     */
    @Test
    void clearAllFilters_copyOnWriteBehavior() {
        // given: a FilterAttachableImpl with a single filter attached
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = mock(Filter.class);
        filterAttachable.addFilter(mockFilter);
        // obtain the first snapshot (should contain the filter)
        List<Filter<String>> firstCopy = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(1, firstCopy.size(), "First copy should contain the single attached filter");
        // when: clearAllFilters is invoked
        filterAttachable.clearAllFilters();
        // then: a new snapshot reflects the cleared state
        List<Filter<String>> secondCopy = filterAttachable.getCopyOfAttachedFiltersList();
        assertTrue(secondCopy.isEmpty(), "Second copy should be empty after clearAllFilters");
        // and: the first snapshot remains unchanged, proving copy‑on‑write
        assertEquals(1, firstCopy.size(), "First copy must remain unchanged after the underlying list is cleared");
    }
}
