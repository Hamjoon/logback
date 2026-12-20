package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_SBTest {

    @Test
    public void testClearAllFilters() {
        // Arrange: create a FilterAttachableImpl and add a couple of mock filters.
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Pre‑condition: the internal filter list should contain the two filters.
        List<Filter<Object>> beforeClear = attachable.getCopyOfFilterList();
        assertEquals("Pre‑condition failed: expected 2 filters before clear", 2, beforeClear.size());

        // Act: clear all filters.
        attachable.clearAllFilters();

        // Assert: the filter list must be empty after the clear operation.
        List<Filter<Object>> afterClear = attachable.getCopyOfFilterList();
        assertTrue("Filter list should be empty after clearAllFilters()", afterClear.isEmpty());

        // Additionally, ensure that the object can accept new filters after being cleared.
        attachable.addFilter(filter1);
        assertEquals("Should be able to add a filter after clearing", 1, attachable.getCopyOfFilterList().size());
    }
}
