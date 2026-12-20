package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class FilterAttachableImpl_clearAllFilters_2_SBDTest {

    @Test
    public void testClearAllFilters() {
        // Create an instance of FilterAttachableImpl
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Add a mock filter to the attachable
        Filter<Object> mockFilter = Mockito.mock(Filter.class);
        attachable.addFilter(mockFilter);

        // Verify that the filter list contains the added filter
        assertEquals("Filter list should contain one filter before clear",
                1, attachable.getCopyOfAttachedFiltersList().size());

        // Invoke the method under test
        attachable.clearAllFilters();

        // Verify that the filter list is now empty
        assertTrue("Filter list should be empty after clearAllFilters",
                attachable.getCopyOfAttachedFiltersList().isEmpty());
    }
}
