package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterAttachableImpl#clearAllFilters()}.
 */
public class FilterAttachableImpl_clearAllFilters_2_STest {

    @Test
    public void testClearAllFilters() {
        // Create an instance of the class under test
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Initially there should be no filters attached
        assertTrue("Filter list should be empty initially",
                attachable.getCopyOfAttachedFiltersList().isEmpty());

        // Add two mock filters
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Verify that both filters are present
        assertEquals("Two filters should be attached after adding", 2,
                attachable.getCopyOfAttachedFiltersList().size());

        // Clear all filters
        attachable.clearAllFilters();

        // After clearing, the list must be empty again
        assertTrue("Filter list should be empty after clearAllFilters()",
                attachable.getCopyOfAttachedFiltersList().isEmpty());

        // Adding a filter after clearing should work normally
        attachable.addFilter(filter1);
        assertEquals("One filter should be attached after re‑adding", 1,
                attachable.getCopyOfAttachedFiltersList().size());
    }
}
