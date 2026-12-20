package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class FilterAttachableImpl_clearAllFilters_2_SDTest {

    @Test
    public void testClearAllFilters() {
        // Create a FilterAttachableImpl for a generic Object type
        FilterAttachableImpl<Object> attachable = new FilterAttachableImpl<>();

        // Verify that the filter list is initially empty
        List<Filter<Object>> beforeAdd = attachable.getCopyOfAttachedFiltersList();
        assertThat(beforeAdd, is(empty()));

        // Add two mock filters
        @SuppressWarnings("unchecked")
        Filter<Object> filter1 = (Filter<Object>) Mockito.mock(Filter.class);
        @SuppressWarnings("unchecked")
        Filter<Object> filter2 = (Filter<Object>) Mockito.mock(Filter.class);
        attachable.addFilter(filter1);
        attachable.addFilter(filter2);

        // Ensure the filters were added
        List<Filter<Object>> afterAdd = attachable.getCopyOfAttachedFiltersList();
        assertThat(afterAdd, hasSize(2));
        assertThat(afterAdd, contains(filter1, filter2));

        // Clear all filters
        attachable.clearAllFilters();

        // Verify that the filter list is now empty
        List<Filter<Object>> afterClear = attachable.getCopyOfAttachedFiltersList();
        assertThat(afterClear, is(empty()));
    }
}
