package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class FilterAttachableImpl_addFilter_1_SBDTest {

    @Test
    public void testAddFilter() {
        // Arrange: create a FilterAttachableImpl instance and a mock Filter
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Filter<Object> mockFilter = (Filter<Object>) Mockito.mock(Filter.class);

        // Pre‑condition: the filter list should be empty
        List<Filter<Object>> before = attachable.getCopyOfAttachedFiltersList();
        assertTrue("Filter list should be empty before adding", before.isEmpty());

        // Act: add the mock filter
        attachable.addFilter(mockFilter);

        // Assert: the filter list now contains exactly the added filter
        List<Filter<Object>> after = attachable.getCopyOfAttachedFiltersList();
        assertEquals("Filter list should contain one element after adding", 1, after.size());
        assertSame("The filter in the list should be the one that was added", mockFilter, after.get(0));
    }
}
