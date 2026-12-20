package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class FilterAttachableImpl_clearAllFilters_2_STest {

    @Test
    public void testClearAllFilters() {
        // Create the object under test
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Create two mock filters and attach them
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);

        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Verify that the filters are indeed attached
        List<Filter<Object>> beforeClear = attachable.getCopyOfAttachedFilters();
        assertThat("Two filters should be attached before clearing", beforeClear, hasSize(2));
        assertThat(beforeClear, containsInAnyOrder(filter1, filter2));

        // Clear all filters
        attachable.clearAllFilters();

        // Verify that the internal list is now empty
        List<Filter<Object>> afterClear = attachable.getCopyOfAttachedFilters();
        assertThat("No filters should remain after clearAllFilters()", afterClear, empty());

        // Adding a new filter after clearing should work normally
        @SuppressWarnings("unchecked")
        Filter<Object> filter3 = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(filter3);
        List<Filter<Object>> afterAdd = attachable.getCopyOfAttachedFilters();
        assertThat(afterAdd, hasSize(1));
        assertThat(afterAdd, contains(filter3));
    }
}
