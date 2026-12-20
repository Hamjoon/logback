package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_SDTest {

    @Test
    public void testClearAllFilters() throws Exception {
        // Create a FilterAttachableImpl instance for a generic Object type
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Add a couple of mock filters to the chain
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Use reflection to inspect the internal filter chain (the public API
        // does not expose a method to retrieve the chain in this version).
        Field chainField = FilterAttachableImpl.class.getDeclaredField("filterChain");
        chainField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Filter<Object>> chain = (List<Filter<Object>>) chainField.get(attachable);

        // Verify that the filters were added
        assertEquals("Filter chain should contain 2 filters before clearing",
                     2, chain.size());

        // Clear all filters
        attachable.clearAllFilters();

        // Verify that the filter chain is now empty
        @SuppressWarnings("unchecked")
        List<Filter<Object>> chainAfterClear = (List<Filter<Object>>) chainField.get(attachable);
        assertTrue("Filter chain should be empty after clearAllFilters()",
                   chainAfterClear.isEmpty());
    }
}
