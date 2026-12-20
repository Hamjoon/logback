package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImpl_addFilter_1_SBTest {

    @Test
    public void testAddFilter() {
        // Arrange: create a FilterAttachableImpl instance and a mock Filter
        FilterAttachableImpl<String> attachable = new FilterAttachableImpl<String>();
        @SuppressWarnings("unchecked")
        Filter<String> mockFilter = (Filter<String>) Mockito.mock(Filter.class);

        // Act: add the mock filter
        attachable.addFilter(mockFilter);

        // Assert: the internal filter list should contain exactly the added filter
        List<Filter<String>> attachedFilters = attachable.getCopyOfAttachedFiltersList();
        assertNotNull("Filter list should not be null", attachedFilters);
        assertEquals("Filter list should contain exactly one element", 1, attachedFilters.size());
        assertSame("The filter in the list should be the one that was added", mockFilter, attachedFilters.get(0));
    }
}
