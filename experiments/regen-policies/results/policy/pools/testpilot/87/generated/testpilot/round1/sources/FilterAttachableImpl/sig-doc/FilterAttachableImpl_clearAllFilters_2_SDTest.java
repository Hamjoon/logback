package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_SDTest {

    @Test
    public void testClearAllFilters() {
        // Create a FilterAttachableImpl instance for a generic Object type
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Add a couple of mock filters to the chain
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Verify that the filters were added
        assertEquals("Filter chain should contain 2 filters before clearing",
                     2, attachable.getCopyOfFilterChain().size());

        // Clear all filters
        attachable.clearAllFilters();

        // Verify that the filter chain is now empty
        assertTrue("Filter chain should be empty after clearAllFilters()",
                   attachable.getCopyOfFilterChain().isEmpty());
    }
}
